package netlib;
import java.util.*;

public class DHTNode {
    private final Map<Long, NetworkEntity> dht;
    private final List<NetworkEntity> primaryEntities;

    public DHTNode() {
        this.dht = new HashMap<>();
        primaryEntities = new ArrayList<>();
    }

    public List<NetworkEntity> getPrimaryEntities() {
        return primaryEntities;
    }

    public void put(NetworkEntity value) {
        dht.put(value.uid, value);
        Node closestNode = NetLib.nodeRing.getClosestNode(value.uid);
        if (closestNode.getUid() == Node.localUid) {
            primaryEntities.add(value);
        }
    }
    public NetworkEntity remove(long key) {
        Node closestNode = NetLib.nodeRing.getClosestNode(key);
        if (closestNode.getUid() == Node.localUid) {
            // Is authority
            primaryEntities.remove(dht.get(key));
        }
        return dht.remove(key);
    }
    public NetworkEntity get(long key) {
        return dht.get(key);
    }
}
