package mopeio;

import org.java_websocket.WebSocket;
import org.java_websocket.handshake.ClientHandshake;
import org.java_websocket.server.WebSocketServer;

import java.net.InetSocketAddress;
import java.nio.ByteBuffer;

/**
 * Step 2b: game server on :7020. Implements only the handshake so far:
 *   255        -> echo (latency probe)
 *   on connect -> [1, u16 players, u16 serverVersion=209]
 * Every other message is logged as hex so the join/input protocol can be reverse-engineered from live traffic.
 */
public class GameServer extends WebSocketServer {
    public static final int CLIENT_VERSION = 209; // client.js reloads the page if the server reports > 209

    public GameServer(int port) { super(new InetSocketAddress("127.0.0.1", port)); }

    public int playerCount() { return getConnections().size(); }

    @Override public void onStart() { System.out.println("[game]   listening on ws://127.0.0.1:" + getPort()); }
    @Override public void onError(WebSocket c, Exception e) { e.printStackTrace(); }
    @Override public void onMessage(WebSocket c, String m) { System.out.println("[game]   text: " + m); }

    @Override public void onOpen(WebSocket c, ClientHandshake h) {
        ByteBuffer r = Msg.out(5);
        r.put((byte) 1).putShort((short) playerCount()).putShort((short) CLIENT_VERSION);
        r.flip();
        c.send(r);
        System.out.println("[game]   + " + c.getRemoteSocketAddress() + " -> sent hello (v" + CLIENT_VERSION + ")");
    }

    @Override public void onClose(WebSocket c, int code, String reason, boolean remote) {
        System.out.println("[game]   - " + c.getRemoteSocketAddress() + " closed");
    }

    @Override public void onMessage(WebSocket c, ByteBuffer m) {
        int op = m.get(0) & 0xFF;
        if (op == 255) { c.send(m); return; }               // ping probe, echo it back
        System.out.println("[game]   <- op " + op + " len " + m.remaining() + ": " + Msg.hex(m));
    }
}
