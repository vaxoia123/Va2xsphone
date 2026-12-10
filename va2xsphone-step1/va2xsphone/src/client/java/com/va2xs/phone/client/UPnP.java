package com.va2xs.phone.client;

import java.net.*;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Asks your router to open the phone's ports automatically (UPnP). */
final class UPnP {
    static volatile String status = "Opening ports...";

    private UPnP() {}

    static void mapPorts(int... ports) {
        try {
            String location = discover();
            if (location == null) { fail(); return; }
            URI loc = URI.create(location);
            HttpClient hc = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(4)).build();
            String xml = hc.send(HttpRequest.newBuilder(loc).timeout(Duration.ofSeconds(5)).build(),
                    HttpResponse.BodyHandlers.ofString()).body();
            Matcher m = Pattern.compile(
                    "<serviceType>(urn:schemas-upnp-org:service:WAN(?:IP|PPP)Connection:\\d)</serviceType>.*?<controlURL>(.*?)</controlURL>",
                    Pattern.DOTALL).matcher(xml);
            if (!m.find()) { fail(); return; }
            String type = m.group(1);
            URI control = loc.resolve(m.group(2).trim());
            String localIp;
            try (DatagramSocket ds = new DatagramSocket()) {
                ds.connect(InetAddress.getByName(loc.getHost()), 1900);
                localIp = ds.getLocalAddress().getHostAddress();
            }
            for (int p : ports) {
                String body = "<?xml version=\"1.0\"?><s:Envelope xmlns:s=\"http://schemas.xmlsoap.org/soap/envelope/\" "
                        + "s:encodingStyle=\"http://schemas.xmlsoap.org/soap/encoding/\"><s:Body>"
                        + "<u:AddPortMapping xmlns:u=\"" + type + "\"><NewRemoteHost></NewRemoteHost>"
                        + "<NewExternalPort>" + p + "</NewExternalPort><NewProtocol>TCP</NewProtocol>"
                        + "<NewInternalPort>" + p + "</NewInternalPort><NewInternalClient>" + localIp + "</NewInternalClient>"
                        + "<NewEnabled>1</NewEnabled><NewPortMappingDescription>va2xs phone</NewPortMappingDescription>"
                        + "<NewLeaseDuration>0</NewLeaseDuration></u:AddPortMapping></s:Body></s:Envelope>";
                HttpRequest rq = HttpRequest.newBuilder(control).timeout(Duration.ofSeconds(5))
                        .header("Content-Type", "text/xml; charset=\"utf-8\"")
                        .header("SOAPAction", "\"" + type + "#AddPortMapping\"")
                        .POST(HttpRequest.BodyPublishers.ofString(body, StandardCharsets.UTF_8)).build();
                int code = hc.send(rq, HttpResponse.BodyHandlers.ofString()).statusCode();
                if (code != 200) { fail(); return; }
            }
            status = "Ports opened automatically";
        } catch (Exception e) {
            fail();
        }
    }

    private static void fail() {
        status = "Couldn't open ports. Forward TCP 25599 + 25600 on your router.";
    }

    private static String discover() {
        String msg = "M-SEARCH * HTTP/1.1\r\nHOST: 239.255.255.250:1900\r\nMAN: \"ssdp:discover\"\r\nMX: 2\r\n"
                + "ST: urn:schemas-upnp-org:device:InternetGatewayDevice:1\r\n\r\n";
        for (int attempt = 0; attempt < 2; attempt++) {
            try (DatagramSocket s = new DatagramSocket()) {
                s.setSoTimeout(2500);
                byte[] b = msg.getBytes(StandardCharsets.UTF_8);
                s.send(new DatagramPacket(b, b.length, InetAddress.getByName("239.255.255.250"), 1900));
                byte[] buf = new byte[2048];
                DatagramPacket in = new DatagramPacket(buf, buf.length);
                s.receive(in);
                String resp = new String(in.getData(), 0, in.getLength(), StandardCharsets.UTF_8);
                Matcher m = Pattern.compile("(?i)location:\\s*(\\S+)").matcher(resp);
                if (m.find()) return m.group(1);
            } catch (Exception ignored) {
            }
        }
        return null;
    }
}
