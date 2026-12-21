package mopeio.assets;

import java.util.Optional;

/** A place an asset can be fetched from, by site-relative path such as "img/logo.png". */
public interface AssetSource {
    String name();
    Optional<byte[]> fetch(String path);
}
