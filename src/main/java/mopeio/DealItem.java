package mopeio;

/** One entry inside a deal: a skin (by id) or a coin grant. */
public record DealItem(String skinId, int coins) {}
