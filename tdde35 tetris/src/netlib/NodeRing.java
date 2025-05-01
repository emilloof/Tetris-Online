package netlib;
import java.util.Collection;
import java.util.SortedMap;
import java.util.TreeMap;

public class NodeRing {
    public static long NodeSpace = 0x10000L;

    private final SortedMap<Long, Node> nodeRing;

    public NodeRing() {
        this.nodeRing = new TreeMap<>();
    }

    public void addNode(Node node) {
        nodeRing.put(node.getUid(), node);
    }

    public Node getClosestNode(long key) {
        if (nodeRing.isEmpty())
            return null;

        if (!nodeRing.containsKey(key)) {
            // Get first node after this key
            var tailMap = nodeRing.tailMap(key);
            key = tailMap.isEmpty() ? nodeRing.firstKey() : tailMap.firstKey();
        }
        return nodeRing.get(key);
    }

    public boolean isPrimaryEntity(long key) {
        return getClosestNode(key).getUid() == Node.localUid;
    }

    public Collection<Node> getNodes() {
        return nodeRing.values();
    }
}
