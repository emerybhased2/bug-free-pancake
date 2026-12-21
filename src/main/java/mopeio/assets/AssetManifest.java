package mopeio.assets;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

/** Inventory of what is cached on disk, grouped by type. */
public final class AssetManifest {
    public record Entry(String path, AssetType type, long size) {}

    public record Summary(int files, long bytes, Map<AssetType, Integer> byType, List<Entry> entries) {}

    private AssetManifest() {}

    public static Summary scan(Path root) throws IOException {
        if (!Files.isDirectory(root)) return new Summary(0, 0, new EnumMap<>(AssetType.class), List.of());
        try (Stream<Path> s = Files.walk(root)) {
            List<Entry> entries = s.filter(Files::isRegularFile).sorted().map(p -> {
                String rel = root.relativize(p).toString().replace('\\', '/');
                try { return new Entry(rel, AssetType.of(rel), Files.size(p)); }
                catch (IOException e) { return new Entry(rel, AssetType.of(rel), -1); }
            }).toList();
            Map<AssetType, Integer> counts = new EnumMap<>(AssetType.class);
            long bytes = 0;
            for (Entry e : entries) { counts.merge(e.type(), 1, Integer::sum); bytes += Math.max(0, e.size()); }
            return new Summary(entries.size(), bytes, counts, entries);
        }
    }
}
