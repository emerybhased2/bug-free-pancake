package mopeio;

import com.google.gson.Gson;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import mopeio.assets.AssetManifest;
import mopeio.render.SpriteLoader;
import mopeio.render.WorldRenderer;
import mopeio.world.World;
import mopeio.world.WorldConfig;
import mopeio.world.WorldGenerator;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Debug endpoints: /world.png?seed=&size=, /world.json?seed=, /assets.json. */
public final class WorldApi {
    private static final Gson GSON = new Gson();
    private final WorldRenderer renderer;
    private final Path assetRoot;

    public WorldApi(SpriteLoader sprites, Path assetRoot) {
        this.renderer = new WorldRenderer(sprites);
        this.assetRoot = assetRoot;
    }

    public void mount(HttpServer http) {
        http.createContext("/world.png", ex -> run(ex, e -> {
            World w = world(e);
            int size = Math.min(2048, Math.max(64, Integer.parseInt(param(e, "size", "800"))));
            send(e, 200, "image/png", renderer.renderPng(w, size));
        }));
        http.createContext("/world.json", ex -> run(ex, e -> {
            World w = world(e);
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("seed", w.config().seed());
            m.put("tiles", w.map().width + "x" + w.map().height);
            m.put("tileCounts", w.tileCounts());
            m.put("animals", w.animals().size());
            m.put("food", w.food().size());
            send(e, 200, "application/json", GSON.toJson(m).getBytes(StandardCharsets.UTF_8));
        }));
        http.createContext("/assets.json", ex -> run(ex, e ->
                send(e, 200, "application/json", GSON.toJson(AssetManifest.scan(assetRoot)).getBytes(StandardCharsets.UTF_8))));
    }

    private static World world(HttpExchange e) {
        return WorldGenerator.generate(WorldConfig.defaults(Long.parseLong(param(e, "seed", "1"))));
    }

    private static String param(HttpExchange e, String k, String def) {
        String q = e.getRequestURI().getRawQuery();
        if (q != null) for (String kv : q.split("&")) { String[] p = kv.split("=", 2); if (p[0].equals(k) && p.length > 1) return p[1]; }
        return def;
    }

    private interface Handler { void handle(HttpExchange e) throws Exception; }

    private static void run(HttpExchange ex, Handler h) throws IOException {
        try (ex) { h.handle(ex); }
        catch (Exception e) {
            byte[] b = ("{\"error\":\"" + e.getClass().getSimpleName() + "\"}").getBytes(StandardCharsets.UTF_8);
            ex.getResponseHeaders().set("Content-Type", "application/json");
            ex.sendResponseHeaders(500, b.length); ex.getResponseBody().write(b);
        }
    }

    private static void send(HttpExchange e, int code, String type, byte[] body) throws IOException {
        e.getResponseHeaders().set("Content-Type", type);
        e.sendResponseHeaders(code, body.length);
        e.getResponseBody().write(body);
    }
}
