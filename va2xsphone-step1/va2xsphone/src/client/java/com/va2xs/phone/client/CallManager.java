
package com.va2xs.phone.client;

import javax.sound.sampled.*;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

/** Direct voice calls between two players over TCP. No server, no extra mods. */
final class CallManager {
    static final int CALL_PORT = 25600;

    enum State { IDLE, CALLING, RINGING, IN_CALL }

    static volatile State state = State.IDLE;
    static volatile String peerName = "";
    static volatile boolean muted = false;
    static volatile String note = "";

    private static volatile Socket sock;

    private static final AudioFormat FMT =
            new AudioFormat(16000f, 16, 1, true, false);

    private CallManager() {}

    static void start() {
        Thread t = new Thread(
                CallManager::listen,
                "va2xsphone-call-listen"
        );
        t.setDaemon(true);
        t.start();
    }

    private static void listen() {
        try (ServerSocket ss = new ServerSocket(CALL_PORT)) {
            while (true) {
                Socket s = ss.accept();

                Thread t = new Thread(
                        () -> incoming(s),
                        "va2xsphone-call-in"
                );

                t.setDaemon(true);
                t.start();
            }
        } catch (Exception e) {
            note = "Can't take calls: port " + CALL_PORT + " is busy";
        }
    }

    // FIXED: variable initialization error
    private static String readLine(InputStream in) throws IOException {
        StringBuilder sb = new StringBuilder();

        while (sb.length() < 1200) {
            int c = in.read();

            if (c == -1) {
                if (sb.length() == 0) {
                    throw new IOException("closed");
                }
                break;
            }

            if (c == '\n') {
                break;
            }

            sb.append((char) c);
        }

        return sb.toString();
    }

    private static void writeLine(Socket s, String line)
            throws IOException {
        s.getOutputStream().write(
                (line + "\n").getBytes(StandardCharsets.UTF_8)
        );
        s.getOutputStream().flush();
    }

    private static void incoming(Socket s) {
        try {
            if (state != State.IDLE) {
                writeLine(s, "BUSY");
                s.close();
                return;
            }

            s.setSoTimeout(5000);

            String[] parts = readLine(s.getInputStream()).split("\t", 2);

            PhoneNet.Contact from =
                    parts.length == 2 && parts[0].equals("RING")
                            ? PhoneNet.parse(parts[1])
                            : null;

            if (from == null) {
                s.close();
                return;
            }

            s.setSoTimeout(0);
            sock = s;
            peerName = from.name();
            muted = false;
            note = "";
            state = State.RINGING;

            long end = System.currentTimeMillis() + 30000;

            while (state == State.RINGING
                    && System.currentTimeMillis() < end) {
                Thread.sleep(200);
            }

            if (state == State.RINGING) {
                writeLine(s, "DECLINE");
                hangup();
            }

        } catch (Exception e) {
            if (state == State.RINGING) {
                hangup();
            }
        }
    }

    static void call(PhoneNet.Contact c) {
        if (state != State.IDLE) return;

        state = State.CALLING;
        peerName = c.name();
        muted = false;
        note = "";

        Thread t = new Thread(() -> {
            try {
                Socket s = new Socket();

                s.connect(
                        new InetSocketAddress(c.host(), CALL_PORT),
                        4000
                );

                sock = s;

                writeLine(s, "RING\t" + PhoneNet.myCode());

                s.setSoTimeout(30000);

                String reply = readLine(s.getInputStream());

                if (state != State.CALLING) {
                    s.close();
                    return;
                }

                if (reply.equals("ACCEPT")) {
                    startAudio(s);
                } else {
                    note = reply.equals("BUSY")
                            ? c.name() + " is busy"
                            : c.name() + " declined";

                    hangup();
                }

            } catch (Exception e) {
                if (state == State.CALLING) {
                    note = "Couldn't reach " + c.name();
                    hangup();
                }
            }
        }, "va2xsphone-call-out");

        t.setDaemon(true);
        t.start();
    }

    static void accept() {
        if (state != State.RINGING) return;

        try {
            writeLine(sock, "ACCEPT");
            startAudio(sock);
        } catch (Exception e) {
            hangup();
        }
    }

    static void decline() {
        try {
            if (sock != null && state == State.RINGING) {
                writeLine(sock, "DECLINE");
            }
        } catch (Exception ignored) {}

        hangup();
    }

    static void hangup() {
        Socket s = sock;
        sock = null;
        state = State.IDLE;

        try {
            if (s != null) s.close();
        } catch (Exception ignored) {}
    }

    private static void startAudio(Socket s) {
        try {
            s.setSoTimeout(0);

            TargetDataLine mic =
                    AudioSystem.getTargetDataLine(FMT);

            mic.open(FMT, 3200);
            mic.start();

            SourceDataLine spk =
                    AudioSystem.getSourceDataLine(FMT);

            spk.open(FMT, 6400);
            spk.start();

            state = State.IN_CALL;

            Thread send = new Thread(() -> {
                byte[] buf = new byte[640];

                try {
                    OutputStream out = s.getOutputStream();

                    while (state == State.IN_CALL) {
                        int n = mic.read(buf, 0, buf.length);

                        if (n <= 0) continue;

                        if (muted) {
                            java.util.Arrays.fill(buf, (byte) 0);
                        }

                        out.write(buf, 0, n);
                    }

                } catch (Exception ignored) {
                } finally {
                    mic.stop();
                    mic.close();
                    hangup();
                }
            }, "va2xsphone-call-send");

            Thread recv = new Thread(() -> {
                byte[] buf = new byte[1280];

                try {
                    InputStream in = s.getInputStream();

                    int n;

                    while (state == State.IN_CALL
                            && (n = in.read(buf)) != -1) {
                        spk.write(buf, 0, n);
                    }

                } catch (Exception ignored) {
                } finally {
                    spk.stop();
                    spk.close();
                    hangup();
                }
            }, "va2xsphone-call-recv");

            send.setDaemon(true);
            recv.setDaemon(true);

            send.start();
            recv.start();

        } catch (Exception e) {
            note = "No microphone or speaker found";
            hangup();
        }
    }
}
