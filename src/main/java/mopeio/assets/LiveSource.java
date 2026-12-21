package mopeio.assets;

import java.util.Optional;

/** Fetches from the live site. Used only to fill gaps the archive does not have (images, skins, sounds). */
public final class LiveSource implements AssetSource {
    private final String origin;

    public LiveSource(String origin) { this.origin = origin.endsWith("/") ? origin : origin + "/"; }
    public LiveSource() { this("https://mope.io/"); }

    @Override public String name() { return origin; }

    @Override public Optional<byte[]> fetch(String path) { return HttpFetcher.get(origin + path); }
}
