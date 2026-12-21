package mopeio.assets;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

/**
 * Disk-backed asset store. get(path) returns the cached file if present, otherwise tries each remote source in
 * order (archive first, then live) and caches the first hit under the store root.
 */
public final class AssetStore {
    private final Path root;
    private final List<AssetSource> remotes;

    public AssetStore(Path root, List<AssetSource> remotes) {
        this.root = root.toAbsolutePath().normalize();
        this.remotes = List.copyOf(remotes);
    }

    public Path root() { return root; }

    /** Maps a site path onto the store directory, refusing anything that escapes it. */
    public Path resolve(String path) {
        String rel = path.startsWith("/") ? path.substring(1) : path;
        int q = rel.indexOf('?'); if (q >= 0) rel = rel.substring(0, q);
        Path p = root.resolve(rel).normalize();
        if (!p.startsWith(root)) throw new IllegalArgumentException("path escapes asset root: " + path);
        return p;
    }

    public Optional<byte[]> get(String path) throws IOException {
        Path file = resolve(path);
        if (Files.isRegularFile(file)) return Optional.of(Files.readAllBytes(file));
        String rel = path.startsWith("/") ? path.substring(1) : path;
        int q = rel.indexOf('?'); if (q >= 0) rel = rel.substring(0, q);
        for (AssetSource s : remotes) {
            Optional<byte[]> b = s.fetch(rel);
            if (b.isPresent()) {
                Files.createDirectories(file.getParent());
                Files.write(file, b.get());
                System.out.println("[assets] " + rel + " <- " + s.name());
                return b;
            }
        }
        return Optional.empty();
    }
}
