package mopeio.world;

/** Size in tiles, tile edge in world units, and the seed. */
public record WorldConfig(int width, int height, int tileSize, long seed) {
    public static WorldConfig defaults(long seed) { return new WorldConfig(160, 160, 32, seed); }
}
