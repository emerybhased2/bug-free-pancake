package mopeio;

/** A shop skin. priceCoins is null when no archived source states the price. */
public record Skin(String id, String animal, String name, String image, Integer priceCoins) {}
