package mopeio;

import java.nio.charset.StandardCharsets;

/** Step 1: rewrites the archived client.js so it talks to our local Java servers instead of mope.io. */
public final class ClientPatcher {
    private ClientPatcher() {}

    public static byte[] patch(byte[] clientJs) {
        String js = new String(clientJs, StandardCharsets.UTF_8);
        // master server (server list + player counts): master1.mope.io:7500 -> 127.0.0.1:7500
        js = js.replace("master1.mope.io", "127.0.0.1");
        // hardcoded game servers: s("USA 1","104.207.132.63",region) -> s("USA 1","127.0.0.1",region)
        js = js.replaceAll("\\bs\\((\"[^\"]+\"),\"\\d{1,3}(?:\\.\\d{1,3}){3}\"", "s($1,\"127.0.0.1\"");
        return js.getBytes(StandardCharsets.UTF_8);
    }
}
