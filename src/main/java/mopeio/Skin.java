package mopeio;

import java.util.List;

/** A cosmetic skin for one creature. Drawn procedurally from its palette; tier 0 is the free starter set. */
public record Skin(String id, String animal, String name, String collection, int tier,
                   List<String> palette, Integer priceCoins) {}
