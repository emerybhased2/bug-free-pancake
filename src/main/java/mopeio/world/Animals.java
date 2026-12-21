package mopeio.world;

import java.util.List;

/** Original creatures for this project's own game (not taken from any other game). Art is drawn procedurally. */
public final class Animals {
    private Animals() {}

    public static final List<AnimalType> ALL = List.of(
            new AnimalType("pebblemouse", "Pebblemouse", Biome.LAND, null, 14),
            new AnimalType("mossback", "Mossback", Biome.LAND, null, 32),
            new AnimalType("lanternmoth", "Lantern Moth", Biome.FOREST, null, 18),
            new AnimalType("thornboar", "Thornboar", Biome.FOREST, null, 28),
            new AnimalType("glimmerfin", "Glimmerfin", Biome.OCEAN, null, 16),
            new AnimalType("tidewhale", "Tidewhale", Biome.OCEAN, null, 44),
            new AnimalType("dunecrab", "Dune Crab", Biome.DESERT, null, 20),
            new AnimalType("sandviper", "Sand Viper", Biome.DESERT, null, 26),
            new AnimalType("frostfox", "Frostfox", Biome.ARCTIC, null, 22));

    public static List<AnimalType> livingIn(Biome b) { return ALL.stream().filter(a -> a.home() == b).toList(); }
}
