package mopeio;

import java.util.List;

/** A bundle of items sold together. priceUsd is null when unknown. */
public record SkinDeal(String id, String name, List<DealItem> items, Double priceUsd) {}
