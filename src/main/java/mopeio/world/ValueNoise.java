package mopeio.world;

/** Seeded 2D value noise with fractal (fbm) layering. Deterministic for a given seed. */
public final class ValueNoise {
    private final long seed;

    public ValueNoise(long seed) { this.seed = seed; }

    private double lattice(int x, int y) {
        long h = seed ^ (x * 0x9E3779B97F4A7C15L) ^ (y * 0xC2B2AE3D27D4EB4FL);
        h ^= h >>> 33; h *= 0xFF51AFD7ED558CCDL; h ^= h >>> 33; h *= 0xC4CEB9FE1A85EC53L; h ^= h >>> 33;
        return (h >>> 11) * (1.0 / (1L << 53));
    }

    private static double smooth(double t) { return t * t * (3 - 2 * t); }

    public double noise(double x, double y) {
        int x0 = (int) Math.floor(x), y0 = (int) Math.floor(y);
        double fx = smooth(x - x0), fy = smooth(y - y0);
        double a = lattice(x0, y0), b = lattice(x0 + 1, y0), c = lattice(x0, y0 + 1), d = lattice(x0 + 1, y0 + 1);
        return (a + (b - a) * fx) + ((c + (d - c) * fx) - (a + (b - a) * fx)) * fy;
    }

    /** Fractal noise in [0,1). */
    public double fbm(double x, double y, int octaves) {
        double sum = 0, amp = 0.5, norm = 0, f = 1;
        for (int i = 0; i < octaves; i++) { sum += amp * noise(x * f, y * f); norm += amp; amp *= 0.5; f *= 2; }
        return sum / norm;
    }
}
