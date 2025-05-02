package netlib;
import java.io.*;
import java.nio.ByteBuffer;
import java.nio.channels.SocketChannel;

public class Node {
    public static long localUid;
    public static boolean localReady = false;
    //public static boolean localAuthority;
    public static int authorityIdCounter = 1;
    public static int entityIdCounter = 1;
    
    private static int playerNr;

    private long uid;
    private SocketChannel socket = null;
    private ByteBuffer buffer;
    private int serverPort;

    private boolean connected;
    private boolean ready;

    private long hashTestPrev = 0;

    public Node(SocketChannel socket) throws IOException {
        this.connected = false;
        this.socket = socket;
    }

    public void Init(long uid) {
        setUid(uid);
        setReady(true);
        NetLib.nodeRing.addNode(this);
    }

    public SocketChannel getSocket() {
        return socket;
    }

    private boolean readFully(SocketChannel socket, ByteBuffer buf) throws IOException {
        while (buf.hasRemaining()) {
            int n = socket.read(buf);
            if (n == -1) return false;
            if (n == 0) Thread.yield();
        }
        return true;
    }

    public Message tryRead() throws IOException {
        ByteBuffer sizeBuffer = ByteBuffer.allocate(4);
        if (!readFully(socket, sizeBuffer))
            return null;

        sizeBuffer.flip();
        int objSize = sizeBuffer.getInt();
        //System.out.println("Object size: " + objSize);
        buffer = ByteBuffer.allocate(objSize);
        if (!readFully(socket, buffer))
            return null;

        buffer.flip();

        /*
        if (hashTestPrev == 0)
            hashTestPrev = buffer.hashCode();
        else if (hashTestPrev != buffer.hashCode()) {
            System.out.println("Buffer: " + buffer.array()[0]);
        }
        System.out.println("buffer: " + buffer.hashCode());
         */
        return deserialize(buffer.array());
    }

    public void send(Message data) throws IOException {
        byte[] bytes = serialize(data);
        buffer = ByteBuffer.allocate(4 + bytes.length);
        buffer.putInt(bytes.length);
        buffer.put(bytes);
        buffer.flip();
        while (buffer.hasRemaining()) {
            socket.write(buffer);
        }
    }

    public long getUid() {
        return uid;
    }
    public void setUid(long uid) {
        this.uid = uid;
    }

    public boolean isConnected() {
        return connected;
    }

    public int getServerPort() {
        return serverPort;
    }

    public void setServerPort(int serverPort) {
        this.serverPort = serverPort;
    }

    public boolean isReady() {
        return ready;
    }

    public void setReady(boolean ready) {
        this.ready = ready;
    }

    static byte[] serialize(final Object obj) {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();

        try (ObjectOutputStream out = new ObjectOutputStream(bos)) {
            out.writeObject(obj);
            out.flush();
            return bos.toByteArray();
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        }
    }

    static Message deserialize(byte[] bytes) {
        ByteArrayInputStream bis = new ByteArrayInputStream(bytes);

        try (ObjectInput in = new ObjectInputStream(bis)) {
            Message m = (Message) in.readObject();
            return m;
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        }
    }

    public static void Broadcast(Message msg) throws IOException {
        for (Node n : NetLib.nodeRing.getNodes()) {
            if (n.getUid() == Node.localUid)
                continue;
            n.send(msg);
        }
    }

	public static int getPlayerNr() {
		return playerNr;
	}

	public static void setPlayerNr(int playerNr) {
		Node.playerNr = playerNr;
	}
}
