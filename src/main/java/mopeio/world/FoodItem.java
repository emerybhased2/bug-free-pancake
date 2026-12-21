package mopeio.world;

/** A food pickup. kind is cosmetic (berry / meat / plankton / cactus / snowberry by biome). */
public record FoodItem(String kind, double x, double y) {
    public static String kindFor(Biome b) {
        return switch (b) {
            case LAND, FOREST -> "berry";
            case OCEAN -> "plankton";
            case DESERT -> "cactus";
            case ARCTIC -> "snowberry";
        };
    }
}
