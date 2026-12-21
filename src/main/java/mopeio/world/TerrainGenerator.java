package mopeio.world;

/**
 * Procedural biome layout. APPROXIMATION: the real mope.io map layout is not in any archive we have; this uses
 * broad bands (arctic north, ocean south, forest west, desert east, land middle) with noisy borders.
 */
public final class TerrainGenerator {
    private TerrainGenerator() {}

    public static WorldMap generate(WorldConfig cfg) {
        WorldMap map = new WorldMap(cfg.width(), cfg.height());
        ValueNoise n = new ValueNoise(cfg.seed());
        for (int y = 0; y < cfg.height(); y++) {
            for (int x = 0; x < cfg.width(); x++) {
                double u = x / (double) cfg.width(), v = y / (double) cfg.height();
                double wob = (n.fbm(x * 0.06, y * 0.06, 4) - 0.5) * 0.28;
                Biome b;
                if (v + wob < 0.20) b = Biome.ARCTIC;
                else if (v + wob > 0.78) b = Biome.OCEAN;
                else if (u + wob < 0.30) b = Biome.FOREST;
                else if (u + wob > 0.70) b = Biome.DESERT;
                else b = Biome.LAND;
                map.set(x, y, b);
            }
        }
        return map;
    }
}
