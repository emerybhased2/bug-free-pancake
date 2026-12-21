package mopeio;

import com.google.gson.Gson;

import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;

/** Shop catalog loaded from the bundled /shop.json (skins seeded from skins present in the 2020 Arquivo.pt captures). */
public final class ShopCatalog {
    public record Data(List<Skin> skins, List<SkinDeal> deals) {}

    private final Data data;

    public ShopCatalog() {
        try (Reader r = new InputStreamReader(ShopCatalog.class.getResourceAsStream("/shop.json"), StandardCharsets.UTF_8)) {
            data = new Gson().fromJson(r, Data.class);
        } catch (Exception e) { throw new IllegalStateException("cannot load shop.json", e); }
    }

    public Data data() { return data; }
    public Optional<Skin> skin(String id) { return data.skins().stream().filter(s -> s.id().equals(id)).findFirst(); }
    public Optional<SkinDeal> deal(String id) { return data.deals().stream().filter(d -> d.id().equals(id)).findFirst(); }
}
