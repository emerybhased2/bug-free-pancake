package mopeio.render;

import mopeio.world.Biome;
import mopeio.world.Entity;
import mopeio.world.FoodItem;
import mopeio.world.World;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Optional;

/** Draws a World to a PNG with Java2D: biome tiles, food dots, and animals (archived sprite or a colored disc). */
public final class WorldRenderer {
    static { System.setProperty("java.awt.headless", "true"); }

    private final SpriteLoader sprites;

    public WorldRenderer(SpriteLoader sprites) { this.sprites = sprites; }

    public byte[] renderPng(World w, int imgSize) throws IOException {
        BufferedImage img = render(w, imgSize);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ImageIO.write(img, "png", out);
        return out.toByteArray();
    }

    public BufferedImage render(World w, int imgSize) {
        int ts = w.config().tileSize();
        double worldW = (double) w.map().width * ts, worldH = (double) w.map().height * ts;
        Camera cam = Camera.fitting(worldW, worldH, imgSize);
        int outW = (int) Math.ceil(worldW * cam.scale()), outH = (int) Math.ceil(worldH * cam.scale());
        BufferedImage img = new BufferedImage(outW, outH, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int tilePx = Math.max(1, (int) Math.ceil(ts * cam.scale()));
        for (int y = 0; y < w.map().height; y++) {
            for (int x = 0; x < w.map().width; x++) {
                g.setColor(new Color(w.map().get(x, y).rgb));
                g.fillRect(cam.sx(x * ts), cam.sy(y * ts), tilePx, tilePx);
            }
        }
        g.setColor(new Color(0, 0, 0, 90));
        for (FoodItem f : w.food()) g.fillOval(cam.sx(f.x()) - 1, cam.sy(f.y()) - 1, 3, 3);

        for (Entity e : w.animals()) {
            int d = Math.max(6, (int) (e.type().radius() * 2 * cam.scale() * 2));
            int cx = cam.sx(e.x()), cy = cam.sy(e.y());
            Optional<BufferedImage> s = e.type().skinImage() == null ? Optional.empty() : sprites.load(e.type().skinImage());
            if (s.isPresent()) {
                g.drawImage(s.get(), cx - d / 2, cy - d / 2, d, d, null);
            } else {
                drawCreature(g, e, cx, cy, d);
            }
        }
        g.dispose();
        return img;
    }

    /** Original procedural art: a body disc tinted per species, two eyes, and a nose pointing along the heading. */
    private static void drawCreature(Graphics2D g, Entity e, int cx, int cy, int d) {
        Color body = Color.getHSBColor((Math.abs(e.type().id().hashCode()) % 360) / 360f, 0.55f, 0.85f);
        g.setColor(body);
        g.fillOval(cx - d / 2, cy - d / 2, d, d);
        g.setColor(body.darker().darker());
        g.drawOval(cx - d / 2, cy - d / 2, d, d);
        double ca = Math.cos(e.angle()), sa = Math.sin(e.angle());
        int eye = Math.max(2, d / 6);
        for (int side = -1; side <= 1; side += 2) {
            int ex = cx + (int) (ca * d * 0.25 - sa * d * 0.2 * side), ey = cy + (int) (sa * d * 0.25 + ca * d * 0.2 * side);
            g.setColor(Color.WHITE); g.fillOval(ex - eye, ey - eye, eye * 2, eye * 2);
            g.setColor(Color.BLACK); g.fillOval(ex - eye / 2, ey - eye / 2, eye, eye);
        }
        g.setColor(body.darker());
        g.fillOval(cx + (int) (ca * d * 0.5) - 2, cy + (int) (sa * d * 0.5) - 2, 4, 4);
    }

    private static Color discColor(Biome b) { return new Color(new Color(b.rgb).darker().getRGB()); }
}
