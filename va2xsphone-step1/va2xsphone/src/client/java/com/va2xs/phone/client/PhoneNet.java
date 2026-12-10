package com.va2xs.phone.client;

import net.fabricmc.loader.api.FabricLoader;

import java.io.*;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.*;

/** Direct player-to-player contacts + messages. No server in the middle. */
public final class PhoneNet {
    public static final int PORT = 25599;

    public record Contact(String name, String host, int port) {
        public String key() { return host + ":" + port; }
    }

    private static volatile String myName = "Player";
    private static volatile String myHost = null;
    public static volatile String status = "";

    private static final List<Contact> contacts = new CopyOnWriteArrayList<>();
    private static final Map<String, List<String>> chats = new ConcurrentHashMap<>();
    private static final ExecutorService pool = Executors.newCachedThreadPool(r -> {
        Thread t = new Thread(r, "va2xsphone-net");
        t.setDaemon(true);
        return t;
    });
    private static boolean started = false;

    private PhoneNet() {}

    public static synchronized void start() {
        if (started) return;
        started = true;
        loadContacts();
        pool.submit(PhoneNet::fetchPublicIp);
        pool.submit(PhoneNet::listen);
        pool.submit(() -> UPnP.mapPorts(PORT, CallManager.CALL_PORT));
        CallManager.start();
    }

    public static void setMyName(String name) {
        if (name != null && !name.isBlank()) myName = name.replace("|", "").replace("\t", "");
    }

    public static String myCode() {
        if (myHost == null) return "(finding your address... close and reopen)";
        return encode(myName, myHost, PORT);
    }

    private static String encode(String name, String host, int port) {
        String raw = name + "|" + host + "|" + port;
        return "va2xs-" + Base64.getUrlEncoder().withoutPadding().encodeToString(raw.getBytes(StandardCharsets.UTF_8));
    }

    public static Contact parse(String code) {
        try {
            String c = code.trim();
            if (c.startsWith("va2xs-")) c = c.substring(6);
            String raw = new String(Base64.getUrlDecoder().decode(c), StandardCharsets.UTF_8);
            int p2 = raw.lastIndexOf('|');
            int p1 = raw.lastIndexOf('|', p2 - 1);
            if (p1 <= 0 || p2 <= p1) return null;
            String name = raw.substring(0, p1);
            String host = raw.substring(p1 + 1, p2);
            int port = Integer.parseInt(raw.substring(p2 + 1));
            if (name.isBlank() || host.isBlank() || port < 1 || port > 65535) return null;
            if (!host.matches("[A-Za-z0-9.:\\-]+")) return null;
            return new Contact(name, host, port);
        } catch (Exception e) {
            return null;
        }
    }

    public static List<Contact> contacts() { return new ArrayList<>(contacts); }

    public static void addContact(Contact c) {
        contacts.removeIf(x -> x.key().equals(c.key()));
        contacts.add(c);
        saveContacts();
    }

    public static List<String> chat(Contact c) {
        List<String> l = chats.get(c.key());
        if (l == null) return List.of();
        synchronized (l) { return new ArrayList<>(l); }
    }

    private static void addLine(String key, String line) {
        List<String> l = chats.computeIfAbsent(key, k -> Collections.synchronizedList(new ArrayList<>()));
        l.add(line);
    }

    public static void send(Contact c, String text) {
        if (myHost == null) {
            status = "Your address isn't ready yet. Try again in a few seconds.";
            return;
        }
        String clean = text.replace("\n", " ").replace("\t", " ");
        if (clean.length() > 500) clean = clean.substring(0, 500);
        final String msg = clean;
        pool.submit(() -> {
            try (Socket s = new Socket()) {
                s.connect(new InetSocketAddress(c.host(), c.port()), 3000);
                Writer w = new OutputStreamWriter(s.getOutputStream(), StandardCharsets.UTF_8);
                w.write(encode(myName, myHost, PORT) + "\t" + msg + "\n");
                w.flush();
                addLine(c.key(), "You: " + msg);
                status = "";
            } catch (Exception e) {
                status = "Couldn't reach " + c.name() + " (offline, or their port isn't open)";
            }
        });
    }

    private static void listen() {
        try (ServerSocket ss = new ServerSocket(PORT)) {
            while (true) {
                Socket s = ss.accept();
                pool.submit(() -> handle(s));
            }
        } catch (Exception e) {
            status = "Can't receive messages: port " + PORT + " is busy";
        }
    }

    private static void handle(Socket s) {
        try (s) {
            s.setSoTimeout(5000);
            InputStreamReader in = new InputStreamReader(s.getInputStream(), StandardCharsets.UTF_8);
            StringBuilder sb = new StringBuilder();
            int ch;
            while (sb.length() < 1200 && (ch = in.read()) != -1 && ch != '\n') sb.append((char) ch);
            String[] parts = sb.toString().split("\t", 2);
            if (parts.length < 2) return;
            Contact from = parse(parts[0]);
            if (from == null) return;
            boolean known = contacts.stream().anyMatch(x -> x.key().equals(from.key()));
            if (!known) addContact(from);
            addLine(from.key(), from.name() + ": " + parts[1]);
        } catch (Exception ignored) {
        }
    }

    private static void fetchPublicIp() {
        try {
            HttpClient hc = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
            HttpRequest rq = HttpRequest.newBuilder(URI.create("https://api.ipify.org")).timeout(Duration.ofSeconds(8)).build();
            String ip = hc.send(rq, HttpResponse.BodyHandlers.ofString()).body().trim();
            if (ip.matches("[0-9a-fA-F.:]+")) myHost = ip;
        } catch (Exception e) {
            status = "Couldn't find your public address (no internet?)";
        }
    }

    private static Path contactsFile() {
        return FabricLoader.getInstance().getConfigDir().resolve("va2xsphone-contacts.txt");
    }

    private static void saveContacts() {
        try {
            List<String> lines = new ArrayList<>();
            for (Contact c : contacts) lines.add(c.name() + "|" + c.host() + "|" + c.port());
            Files.write(contactsFile(), lines, StandardCharsets.UTF_8);
        } catch (Exception ignored) {
        }
    }

    private static void loadContacts() {
        try {
            Path f = contactsFile();
            if (!Files.exists(f)) return;
            for (String line : Files.readAllLines(f, StandardCharsets.UTF_8)) {
                String[] p = line.split("\\|");
                if (p.length == 3) contacts.add(new Contact(p[0], p[1], Integer.parseInt(p[2])));
            }
        } catch (Exception ignored) {
        }
    }
}
