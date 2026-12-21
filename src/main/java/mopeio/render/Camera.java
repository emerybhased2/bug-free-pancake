package mopeio.render;

/** World-to-image mapping: a window onto the world at a zoom. */
public record Camera(double worldX, double worldY, double scale) {
    public int sx(double wx) { return (int) Math.round((wx - worldX) * scale); }
    public int sy(double wy) { return (int) Math.round((wy - worldY) * scale); }
    public static Camera fitting(double worldW, double worldH, int imgW) { return new Camera(0, 0, imgW / Math.max(worldW, worldH)); }
}
