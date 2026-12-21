package mopeio.assets;

import java.util.Optional;

/** Fetches from Arquivo.pt as it was at one capture timestamp (original bytes, "id_" replay). */
public final class ArchiveSource implements AssetSource {
    private final String timestamp;

    public ArchiveSource(String timestamp) { this.timestamp = timestamp; }

    @Override public String name() { return "arquivo.pt@" + timestamp; }

    @Override public Optional<byte[]> fetch(String path) {
        return HttpFetcher.get("https://arquivo.pt/noFrame/replay/" + timestamp + "id_/https://mope.io/" + path);
    }
}
