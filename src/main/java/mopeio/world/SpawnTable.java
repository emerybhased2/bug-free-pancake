package mopeio.world;

/** How densely each biome is populated (per 100 tiles). Tunable placeholders. */
public final class SpawnTable {
    private SpawnTable() {}

    public static double animalsPer100Tiles(Biome b) {
        return switch (b) { case OCEAN -> 0.9; case ARCTIC -> 0.6; case DESERT -> 0.7; case FOREST -> 1.0; case LAND -> 0.8; };
    }

    public static double foodPer100Tiles(Biome b) {
        return switch (b) { case OCEAN -> 6; case ARCTIC -> 3; case DESERT -> 3; case FOREST -> 9; case LAND -> 7; };
    }
}
