package mopeio;

/** One entry inside a deal: a skin (skinId != null) and/or a coin grant. */
public record DealItem(String skinId, int coins) {}
