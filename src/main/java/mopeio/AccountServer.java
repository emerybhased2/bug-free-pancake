package mopeio;

import com.google.gson.Gson;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Local account + shop API (in-memory), mounted on the HTTP server under /api:
 *   GET  /api/regions                    region list parsed from client.js
 *   GET  /api/shop                       skins + deals
 *   POST /api/account/guest              create guest account
 *   GET  /api/account?id=                account state
 *   POST /api/dev/grant?id=&coins=       dev-only: add coins
 *   POST /api/shop/buy?id=&skin=         buy a skin (409 if its price is unknown or coins are short)
 *   POST /api/shop/deal?id=&deal=        buy a deal: grants every skin and coin item in it
 */
public final class AccountServer {
    private static final Gson GSON = new Gson();
    private final Map<String, Account> accounts = new ConcurrentHashMap<>();
    private final ShopCatalog shop;
    private final RegionList regions;

    public AccountServer(ShopCatalog shop, RegionList regions) { this.shop = shop; this.regions = regions; }

    public void mount(HttpServer http) { http.createContext("/api/", this::handle); }

    private void handle(HttpExchange ex) throws IOException {
        try (ex) {
            String path = ex.getRequestURI().getPath();
            Map<String, String> q = query(ex.getRequestURI().getRawQuery());
            switch (ex.getRequestMethod() + " " + path) {
                case "GET /api/regions" -> json(ex, 200, regions.byRegion());
                case "GET /api/shop" -> json(ex, 200, shop.data());
                case "POST /api/account/guest" -> {
                    Account a = new Account(UUID.randomUUID().toString(), "guest");
                    accounts.put(a.id, a);
                    json(ex, 200, a);
                }
                case "GET /api/account" -> account(ex, q).ifPresent(a -> send(ex, 200, a));
                case "POST /api/dev/grant" -> account(ex, q).ifPresent(a -> {
                    a.coins += Integer.parseInt(q.getOrDefault("coins", "0"));
                    send(ex, 200, a);
                });
                case "POST /api/shop/buy" -> account(ex, q).ifPresent(a -> {
                    var skin = shop.skin(q.getOrDefault("skin", ""));
                    if (skin.isEmpty()) send(ex, 404, Map.of("error", "unknown skin"));
                    else if (skin.get().priceCoins() == null) send(ex, 409, Map.of("error", "price unknown (no archived source)"));
                    else if (a.ownedSkins.contains(skin.get().id())) send(ex, 409, Map.of("error", "already owned"));
                    else if (a.coins < skin.get().priceCoins()) send(ex, 409, Map.of("error", "not enough coins"));
                    else { a.coins -= skin.get().priceCoins(); a.ownedSkins.add(skin.get().id()); send(ex, 200, a); }
                });
                case "POST /api/shop/deal" -> account(ex, q).ifPresent(a -> {
                    var deal = shop.deal(q.getOrDefault("deal", ""));
                    if (deal.isEmpty()) { send(ex, 404, Map.of("error", "unknown deal")); return; }
                    if (a.coins < deal.get().priceCoins()) { send(ex, 409, Map.of("error", "not enough coins")); return; }
                    a.coins -= deal.get().priceCoins();
                    for (DealItem it : deal.get().items()) {
                        if (it.skinId() != null) a.ownedSkins.add(it.skinId());
                        a.coins += it.coins();
                    }
                    send(ex, 200, a);
                });
                default -> json(ex, 404, Map.of("error", "not found"));
            }
        }
    }

    private java.util.Optional<Account> account(HttpExchange ex, Map<String, String> q) {
        Account a = accounts.get(q.getOrDefault("id", ""));
        if (a == null) { send(ex, 404, Map.of("error", "unknown account")); return java.util.Optional.empty(); }
        return java.util.Optional.of(a);
    }

    private void json(HttpExchange ex, int code, Object body) throws IOException { sendChecked(ex, code, body); }
    private void send(HttpExchange ex, int code, Object body) { try { sendChecked(ex, code, body); } catch (IOException e) { throw new RuntimeException(e); } }

    private void sendChecked(HttpExchange ex, int code, Object body) throws IOException {
        byte[] b = GSON.toJson(body).getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "application/json");
        ex.sendResponseHeaders(code, b.length);
        ex.getResponseBody().write(b);
    }

    private static Map<String, String> query(String raw) {
        Map<String, String> m = new ConcurrentHashMap<>();
        if (raw == null) return m;
        for (String kv : raw.split("&")) {
            String[] p = kv.split("=", 2);
            m.put(java.net.URLDecoder.decode(p[0], StandardCharsets.UTF_8), p.length > 1 ? java.net.URLDecoder.decode(p[1], StandardCharsets.UTF_8) : "");
        }
        return m;
    }
}
