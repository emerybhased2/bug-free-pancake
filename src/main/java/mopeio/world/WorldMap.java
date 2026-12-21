package mopeio.world;

/** Grid of biomes. */
public final class WorldMap {
    private final Biome[][] tiles;
    public final int width, height;

    public WorldMap(int width, int height) {
        this.width = width; this.height = height;
        this.tiles = new Biome[height][width];
    }

    public Biome get(int x, int y) { return tiles[y][x]; }
    public void set(int x, int y, Biome b) { tiles[y][x] = b; }
    public boolean in(int x, int y) { return x >= 0 && y >= 0 && x < width && y < height; }
}
