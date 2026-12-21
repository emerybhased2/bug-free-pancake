package mopeio;

import java.util.List;

/** A discounted bundle: its items are granted together for priceCoins. */
public record SkinDeal(String id, String name, List<DealItem> items, int priceCoins) {}
