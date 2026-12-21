package mopeio;

import org.java_websocket.WebSocket;
import org.java_websocket.handshake.ClientHandshake;
import org.java_websocket.server.WebSocketServer;

import java.net.InetSocketAddress;
import java.nio.ByteBuffer;

/** Step 2a: fake master server. Client sends [200]; we answer [100, u32 total, u16 n, n*(u32 ip, u16 players)]. */
public class MasterServer extends WebSocketServer {
    private final GameServer game;

    public MasterServer(int port, GameServer game) {
        super(new InetSocketAddress("127.0.0.1", port));
        this.game = game;
    }

    @Override public void onOpen(WebSocket c, ClientHandshake h) { System.out.println("[master] client connected"); }
    @Override public void onClose(WebSocket c, int code, String reason, boolean remote) { }
    @Override public void onError(WebSocket c, Exception e) { e.printStackTrace(); }
    @Override public void onStart() { System.out.println("[master] listening on ws://127.0.0.1:" + getPort()); }
    @Override public void onMessage(WebSocket c, String m) { System.out.println("[master] text: " + m); }

    @Override public void onMessage(WebSocket c, ByteBuffer m) {
        int op = m.get(0) & 0xFF;
        System.out.println("[master] <- " + Msg.hex(m));
        if (op == 200) {
            int players = game.playerCount();
            ByteBuffer r = Msg.out(1 + 4 + 2 + 4 + 2);
            r.put((byte) 100).putInt(players).putShort((short) 1)
                    .putInt(0x7F000001)            // 127.0.0.1, matches the patched server list
                    .putShort((short) players);
            r.flip();
            c.send(r);
            System.out.println("[master] -> server list (1 server, " + players + " players)");
        }
    }
}
