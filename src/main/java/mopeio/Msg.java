package mopeio;

import java.nio.ByteBuffer;

/** Tiny big-endian reader/writer matching the client's T (reader) and x (writer) classes. */
public final class Msg {
    private Msg() {}

    public static ByteBuffer out(int size) { return ByteBuffer.allocate(size); }

    public static String hex(ByteBuffer b) {
        StringBuilder sb = new StringBuilder();
        ByteBuffer d = b.duplicate();
        while (d.hasRemaining()) sb.append(String.format("%02x ", d.get()));
        return sb.toString().trim();
    }
}
