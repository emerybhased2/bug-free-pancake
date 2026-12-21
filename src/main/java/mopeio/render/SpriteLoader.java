package mopeio.render;

import mopeio.assets.AssetStore;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/** Loads sprite images through the AssetStore (disk, archive, live) and memoizes them, including misses. */
public final class SpriteLoader {
    private final AssetStore store;
    private final Map<String, Optional<BufferedImage>> cache = new ConcurrentHashMap<>();

    public SpriteLoader(AssetStore store) { this.store = store; }

    public Optional<BufferedImage> load(String path) {
        return cache.computeIfAbsent(path, p -> {
            try {
                Optional<byte[]> b = store.get(p);
                if (b.isEmpty()) return Optional.empty();
                return Optional.ofNullable(ImageIO.read(new ByteArrayInputStream(b.get())));
            } catch (Exception e) {
                return Optional.empty();
            }
        });
    }
}
