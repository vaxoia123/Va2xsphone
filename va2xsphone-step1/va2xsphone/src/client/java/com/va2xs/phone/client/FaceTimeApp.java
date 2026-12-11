package com.va2xs.phone.client;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import java.util.List;

/** Voice calls. Pick a contact with Up/Down, Enter to call. */
final class FaceTimeApp {
    private static int sel = 0;

    private FaceTimeApp() {}

    static boolean wantsAttention() { return CallManager.state == CallManager.State.RINGING; }

    /** Returns true when the app wants to go back to the home screen. */
    static boolean onKey(int k) {
        switch (CallManager.state) {
            case IDLE -> {
                List<PhoneNet.Contact> list = PhoneNet.contacts();
                if (k == PhoneOverlay.BACK) return true;
                if (list.isEmpty()) return false;
                if (k == PhoneOverlay.UP) sel = (sel + list.size() - 1) % list.size();
                else if (k == PhoneOverlay.DOWN) sel = (sel + 1) % list.size();
                else if (k == PhoneOverlay.ENTER) CallManager.call(list.get(Math.min(sel, list.size() - 1)));
            }
            case CALLING -> { if (k == PhoneOverlay.BACK) CallManager.hangup(); }
            case RINGING -> {
                if (k == PhoneOverlay.ENTER) CallManager.accept();
                else if (k == PhoneOverlay.BACK) CallManager.decline();
            }
            case IN_CALL -> {
                if (k == PhoneOverlay.ENTER) CallManager.muted = !CallManager.muted;
                else if (k == PhoneOverlay.BACK) CallManager.hangup();
            }
        }
        return false;
    }

    static void render(GuiGraphicsExtractor g, Font font, int x, int y, int w, int h) {
        g.text(font, "FaceTime", x + 4, y + 4, 0xFFFFFFFF, true);
        switch (CallManager.state) {
            case IDLE -> {
                List<PhoneNet.Contact> list = PhoneNet.contacts();
                if (list.isEmpty()) {
                    g.text(font, "No contacts yet.", x + 4, y + 24, 0xFFB0B8C8, false);
                    g.text(font, "Add one in Contacts.", x + 4, y + 36, 0xFFB0B8C8, false);
                }
                for (int i = 0; i < Math.min(5, list.size()); i++) {
                    int ry = y + 20 + i * 20;
                    g.fill(x, ry, x + w, ry + 17, i == Math.min(sel, list.size() - 1) ? 0xFF4C6FA8 : 0xFF33445E);
                    g.text(font, list.get(i).name(), x + 6, ry + 5, 0xFFFFFFFF, false);
                }
                if (!CallManager.note.isEmpty()) g.text(font, CallManager.note, x + 2, y + h - 40, 0xFFFFE08A, false);
                g.text(font, "Enter = call", x + 2, y + h - 28, 0xFFB0B8C8, false);
                g.text(font, "Back = home", x + 2, y + h - 16, 0xFFB0B8C8, false);
            }
            case CALLING -> {
                g.text(font, "Calling...", x + 4, y + 30, 0xFFFFFFFF, false);
                g.text(font, CallManager.peerName, x + 4, y + 44, 0xFFB0FFB0, false);
                g.text(font, "Back = cancel", x + 4, y + h - 16, 0xFFB0B8C8, false);
            }
            case RINGING -> {
                g.text(font, "Incoming call", x + 4, y + 30, 0xFFFFFFFF, false);
                g.text(font, CallManager.peerName, x + 4, y + 44, 0xFFB0FFB0, false);
                g.text(font, "Enter = answer", x + 4, y + h - 28, 0xFFB0B8C8, false);
                g.text(font, "Back = decline", x + 4, y + h - 16, 0xFFB0B8C8, false);
            }
            case IN_CALL -> {
                g.text(font, "In call", x + 4, y + 30, 0xFFFFFFFF, false);
                g.text(font, CallManager.peerName, x + 4, y + 44, 0xFFB0FFB0, false);
                g.text(font, CallManager.muted ? "MUTED" : "Mic on", x + 4, y + 60, CallManager.muted ? 0xFFFF7777 : 0xFF77FF77, false);
                g.text(font, "Enter = mute", x + 4, y + h - 28, 0xFFB0B8C8, false);
                g.text(font, "Back = hang up", x + 4, y + h - 16, 0xFFB0B8C8, false);
            }
        }
        g.text(font, UPnP.status.length() > 20 ? UPnP.status.substring(0, 20) : UPnP.status, x + 2, y + h - 4, 0xFF7F8AA0, false);
    }
}
