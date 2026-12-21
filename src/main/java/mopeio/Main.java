package mopeio;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Picks one random 2021 capture of mope.io from Arquivo.pt (the Portuguese web archive),
 * saves it under ./capture/<timestamp>/ and serves it on http://localhost:8080.
 * Assets (css/js/img) are pulled from the same capture on first request and cached on disk.
 *
 * Usage: java -jar mopeio-archive-1.0.jar [--timestamp 20210114134629] [--port 8080]
 */
public class Main {
    static final String SITE = "https://mope.io/";
    static final HttpClient HTTP = HttpClient.newBuilder()
            .followRedirects(HttpClient.Redirect.ALWAYS).build();

    public static void main(String[] args) throws Exception {
        String ts = null;
        int port = 8080;
        for (int i = 0; i < args.length - 1; i++) {
            if (args[i].equals("--timestamp")) ts = args[i + 1];
            if (args[i].equals("--port")) port = Integer.parseInt(args[i + 1]);
        }
        if (ts == null) ts = randomCapture2021();
        System.out.println("Using Arquivo.pt capture " + ts + "  (https://arquivo.pt/wayback/" + ts + "/" + SITE + ")");

        Path dir = Path.of("capture", ts);
        Files.createDirectories(dir);
        Path index = dir.resolve("index.html");
        if (!Files.exists(index)) Files.write(index, fetch(replayUrl(ts, SITE)).body());

        final String stamp = ts;
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", port), 0);
        server.createContext("/", ex -> serve(ex, dir, stamp));
        byte[] originalClient = Files.exists(dir.resolve("client.js")) ? Files.readAllBytes(dir.resolve("client.js"))
                : fetch(replayUrl(stamp, SITE + "client.js")).body();
        Files.createDirectories(dir);
        Files.write(dir.resolve("client.js"), originalClient);
        new AccountServer(new ShopCatalog(), new RegionList(originalClient)).mount(server);
        mopeio.assets.AssetStore store = new mopeio.assets.AssetStore(dir, java.util.List.of(
                new mopeio.assets.ArchiveSource(stamp), new mopeio.assets.LiveSource()));
        new WorldApi(new mopeio.render.SpriteLoader(store), dir).mount(server);
        server.setExecutor(java.util.concurrent.Executors.newFixedThreadPool(8));
        server.start();
        GameServer game = new GameServer(7020);
        game.start();
        new MasterServer(7500, game).start();
        System.out.println("Serving on http://localhost:" + port + "/  (Ctrl+C to stop)");
    }

    /** Queries the Arquivo.pt CDX API and returns a random successful HTML capture from 2021. */
    static String randomCapture2021() throws Exception {
        String api = "https://arquivo.pt/wayback/cdx?url=" + URLEncoder.encode("mope.io", StandardCharsets.UTF_8)
                + "&from=20210101&to=20211231&output=json&filter=status:200&filter=mime:text/html";
        String body = new String(fetch(api).body(), StandardCharsets.UTF_8);
        List<String> stamps = new ArrayList<>();
        Matcher m = Pattern.compile("\"timestamp\":\\s*\"(\\d{14})\"").matcher(body);
        while (m.find()) stamps.add(m.group(1));
        if (stamps.isEmpty()) throw new IllegalStateException("No 2021 captures found");
        return stamps.get(new Random().nextInt(stamps.size()));
    }

    static String replayUrl(String ts, String url) {
        // "id_" asks for the original bytes, without Arquivo.pt's toolbar / link rewriting
        return "https://arquivo.pt/noFrame/replay/" + ts + "id_/" + url;
    }

    static HttpResponse<byte[]> fetch(String url) throws IOException, InterruptedException {
        return HTTP.send(HttpRequest.newBuilder(URI.create(url)).header("User-Agent", "mopeio-archive-demo").build(),
                HttpResponse.BodyHandlers.ofByteArray());
    }

    static void serve(HttpExchange ex, Path dir, String ts) throws IOException {
        try (ex) {
            String path = ex.getRequestURI().getPath();
            if (path.equals("/")) path = "/index.html";
            Path file = dir.resolve(path.substring(1)).normalize();
            if (!file.startsWith(dir.normalize())) { ex.sendResponseHeaders(403, -1); return; }
            if (!Files.isRegularFile(file)) {
                // Query strings are cache-busters (client.js?x=<now>); with them Arquivo.pt can answer with a
                // different archived build, so always look the file up by path only.
                HttpResponse<byte[]> r = fetch(replayUrl(ts, SITE + path.substring(1)));
                if (r.statusCode() != 200) { ex.sendResponseHeaders(404, -1); return; }
                Files.createDirectories(file.getParent());
                Files.write(file, r.body());
            }
            byte[] data = Files.readAllBytes(file);
            if (path.equals("/client.js")) data = ClientPatcher.patch(data); // point the client at our Java servers
            ex.getResponseHeaders().set("Content-Type", type(file.toString()));
            ex.sendResponseHeaders(200, data.length);
            ex.getResponseBody().write(data);
        } catch (Exception e) {
            ex.sendResponseHeaders(502, -1);
        }
    }

    static String type(String name) {
        Map<String, String> t = Map.of("html", "text/html; charset=utf-8", "css", "text/css", "js", "text/javascript",
                "png", "image/png", "jpg", "image/jpeg", "ico", "image/x-icon", "svg", "image/svg+xml",
                "mp3", "audio/mpeg", "json", "application/json");
        return t.getOrDefault(name.substring(name.lastIndexOf('.') + 1).toLowerCase(), "application/octet-stream");
    }
}
