package netlib;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.BindException;
import java.net.InetSocketAddress;
import java.nio.channels.SelectionKey;
import java.nio.channels.Selector;
import java.nio.channels.ServerSocketChannel;
import java.nio.channels.SocketChannel;
import java.util.*;

public class NetLib {
	public static final int DEFAULT_PORT = 5456;
	
    public static ServerSocketChannel serverSocket;
    public static Selector selector;

    private static boolean sessionAuthority = false;
    public static DHTNode DHT;
    public static NodeRing nodeRing;

    public static List<EntityUpdateMessage> dirtyEntities;
    
    public static boolean isSessionAuthority() {
    	return sessionAuthority;
    }

    private static void InitLocalNode(long uid) throws IOException {
        Node.localUid = uid;
        Node selfDummy = new Node(null);
        selfDummy.setUid(uid);
        nodeRing.addNode(selfDummy);
        Node.localReady = true;
    }

    private static Node Connect(Selector selector, InetSocketAddress socketAddress) throws IOException {
        try {
            // Connect to session
            SocketChannel socket = SocketChannel.open(socketAddress);
            socket.configureBlocking(false);
            Node n = new Node(socket);
            socket.register(selector, SelectionKey.OP_READ, n);
            if (!socket.socket().isConnected())
                throw new IOException("Not connected!");
            return n;
        } catch (IOException e) {
            throw new IOException(e);
        }
    }

    private static void ForwardEntityUpdate(long entity, Node sender, Message message) throws IOException {
        // We are authority -- send update to all nodes
        System.out.println("Forwarding update of entity: " + entity);
        for (Node n : nodeRing.getNodes()) {
            // Ignore ourselves and sender (TODO: maybe don't ignore sender?)
            if (n.getUid() == Node.localUid || n.getUid() == sender.getUid())
                continue;
            n.send(message);
        }
    }

    private static void AcceptClientConnection() throws IOException {
        SocketChannel client = serverSocket.accept();
        client.configureBlocking(false);
        Node n = new Node(client);
        client.register(selector, SelectionKey.OP_READ, n);
    }

    private static void SendEntitiesToNode(Node node) throws IOException {
        for (NetworkEntity entity : DHT.getPrimaryEntities()) {
            EntityUpdateMessage newEntity = new EntityUpdateMessage(EntityUpdateType.ENTITY_SPAWN, entity);
            node.send(newEntity);
        }
    }

    public static void Init(boolean authority, String ip) throws IOException {
        //NetLib.game = game;
    	sessionAuthority = authority;
        DHT = new DHTNode();
        nodeRing = new NodeRing();
        dirtyEntities = new ArrayList<>();
        selector = Selector.open();
        serverSocket = ServerSocketChannel.open();

        BufferedReader stdIn = new BufferedReader(new InputStreamReader(System.in));
        // Demo:
        /*
        System.out.println("Welcome to the distributed networking lib");
        System.out.println("Is this node already connected to a session (Y/n)");
        String userInput = stdIn.readLine();
        if (!userInput.equalsIgnoreCase("n")) {
            sessionAuthority = true;
            Node.localAuthority = true;
        }
        */

        int port = DEFAULT_PORT;
        if (sessionAuthority) {
            //port = DEFAULT_PORT;
            InitLocalNode(Node.authorityIdCounter++ * NodeRing.NodeSpace);
        }

        while (port < DEFAULT_PORT + 100) {
            try {
                serverSocket.bind(new InetSocketAddress("0.0.0.0", port));
                break;
            } catch (BindException e) {
                port++;
            }
        }
        System.out.println("Node server started. Listening on port: " + port);
        serverSocket.configureBlocking(false);
        serverSocket.register(selector, SelectionKey.OP_ACCEPT);

        if (!sessionAuthority) {
            // Not in session
        	/*
            System.out.print("Enter IP (default: 127.0.0.1): ");
            userInput = stdIn.readLine();
            if (userInput.isEmpty()) {
                userInput = "127.0.0.1";
            }
            */

            Node n = Connect(selector, new InetSocketAddress(ip, DEFAULT_PORT));

            JoinRequestMessage joinRequest = new JoinRequestMessage(port);
            n.send(joinRequest);
        }
    }

    public static void WaitUntilJoined() throws IOException {
        boolean joined = false;
        while (!joined) {
            int selected = selector.select();
            if (selected > 0) {
                Set<SelectionKey> selectedKeys = selector.selectedKeys();
                Iterator<SelectionKey> iter = selectedKeys.iterator();

                while (iter.hasNext()) {
                    SelectionKey key = iter.next();

                    if (key.isAcceptable()) {
                        // Add client
                        AcceptClientConnection();
                    }
                    if (key.isReadable()) {
                        // Read from node
                        Node client = (Node) key.attachment();
                        Message message = client.tryRead();

                        if (message != null) {
                            switch (message.header) {
                                case JOIN_RESPONSE -> {
                                    if (client.isReady()) {
                                        System.out.println("Node already ready!");
                                    }
                                    JoinResponseMessage res = (JoinResponseMessage) message;
                                    //System.out.printf("Join response: ID: %X, Source: %X\n", res.assignedID, res.sourceID);
                                    System.out.println("Join response: ID: " + res.assignedID + ", Source: " + res.sourceID);
                                    InitLocalNode(res.assignedID);
                                    Node.setPlayerNr(res.playerNr);
                                    client.Init(res.sourceID);
                                    joined = true;
                                }
                                default -> {
                                    System.out.println("Unexpected message received before JOIN_RESPONSE!");
                                }
                            }
                        }
                    }
                    iter.remove();
                }
            }
        }
    }

    public static void ProcessSelector() throws IOException {
        while (selector.selectNow() > 0) {
            Set<SelectionKey> selectedKeys = selector.selectedKeys();
            Iterator<SelectionKey> iter = selectedKeys.iterator();

            while (iter.hasNext()) {
                SelectionKey key = iter.next();

                if (key.isAcceptable()) {
                    // Add client
                    AcceptClientConnection();
                }
                if (key.isReadable()) {
                    // Read from node
                    Node client = (Node) key.attachment();
                    Message message = client.tryRead();

                    if (message != null) {
                        switch (message.header) {
                            case JOIN_REQUEST -> {
                                System.out.println("Got join request");

                                // Set server port
                                JoinRequestMessage req = (JoinRequestMessage) message;
                                client.setServerPort(req.serverPort);

                                // Send response
                                long clientID = Node.authorityIdCounter++ * NodeRing.NodeSpace;
                                JoinResponseMessage res = new JoinResponseMessage(Node.authorityIdCounter - 2, Node.localUid, clientID);
                                client.Init(clientID);
                                client.send(res);

                                // Send entities
                                SendEntitiesToNode(client);

                                // Broadcast new join to all other nodes
                                JoinInfoMessage joinInfo = new JoinInfoMessage(client.getSocket().socket().getInetAddress(), req.serverPort);
                                for (Node n : nodeRing.getNodes()) {
                                    if (n.getUid() != client.getUid() && n.getUid() != Node.localUid) {
                                        n.send(joinInfo);
                                    }
                                }
                            }
                            case JOIN_INFO -> {
                                // TODO: Make sure local node is initialised (Join Response received)
                                JoinInfoMessage info = (JoinInfoMessage) message;
                                System.out.println("Got join info about node: " + info.address.getHostAddress() + ":" + info.port);

                                // Connect to node
                                InetSocketAddress incomingNode = new InetSocketAddress(info.address, info.port);
                                Node n = Connect(selector, incomingNode);

                                // Send handshake
                                Handshake hs = new Handshake(Node.localUid, true);
                                n.send(hs);
                            }
                            case HANDSHAKE -> {
                                // TODO: Make sure local node is initialised (Join Response received)
                                Handshake hs = (Handshake) message;
                                client.Init(hs.uid);
                                System.out.println("Got handshake from: " + hs.uid);
                                if (hs.initiating) {
                                    // Send handshake back
                                    Handshake handshake = new Handshake(Node.localUid, false);
                                    client.send(handshake);
                                }
                                // Send entities
                                SendEntitiesToNode(client);
                            }
                            case ENTITY_UPDATE -> {
                                EntityUpdateMessage entityUpdate = (EntityUpdateMessage) message;
                                NetworkEntity entity = entityUpdate.entity;

                                // Find authority
                                Node auth = nodeRing.getClosestNode(entity.uid);
                                if (auth.getUid() == Node.localUid) {
                                    ForwardEntityUpdate(entity.uid, client, entityUpdate);
                                }

                                switch (entityUpdate.updateType) {
                                    case ENTITY_SPAWN -> {
                                        System.out.println("Spawn entity: " + entity.uid);
                                        DHT.put(entity);
                                        entity.onUpdated();
                                    }
                                    case ENTITY_DELETE -> {
                                        System.out.println("Delete entity: " + entity.uid);
                                        DHT.remove(entity.uid);
                                        entity.onDeleted();
                                    }
                                    case ENTITY_UPDATE -> {
                                        System.out.println("Update entity: " + entity.uid + ". X: " + entity.x + ", Y: " + entity.y);
                                        DHT.put(entity);
                                        entity.onUpdated();
                                    }
                                }
                            }
                        }
                    }
                }
                iter.remove();
            }
        }
    }

    public static void Update() throws IOException {
        if (Node.localReady) {
            List<NetworkEntity> primaryEntities = DHT.getPrimaryEntities();
            List<NetworkEntity> entitiesToDestroy = new ArrayList<>();

            for (NetworkEntity entity : primaryEntities) {
                if (entity.update()) {
                    entitiesToDestroy.add(entity);
                }
            }
            for (NetworkEntity entity : entitiesToDestroy) {
                NetworkEntity.destroyNetworkEntity(entity);
            }

            for (EntityUpdateMessage update : dirtyEntities) {
                Node auth = nodeRing.getClosestNode(update.entity.uid);
                if (auth.getUid() == Node.localUid) {
                    // We are authority -- broadcast to all nodes
                    Node.Broadcast(update);
                }
                else {
                    // Otherwise send to authority
                    auth.send(update);
                }
            }
            dirtyEntities.clear();
        }
    }
}
