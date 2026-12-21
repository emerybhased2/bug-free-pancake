package mopeio.world;

/** A creature and its home biome. skinImage is optional (null = drawn procedurally). Radius is a placeholder. */
public record AnimalType(String id, String name, Biome home, String skinImage, double radius) {}
