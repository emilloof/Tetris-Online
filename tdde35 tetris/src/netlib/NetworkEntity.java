package netlib;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;

public class NetworkEntity implements Serializable {
    protected long uid;
    public int x, y;
    private transient boolean dirty;

    private static List<Long> FreeEntityIDs = new ArrayList<>();

    public NetworkEntity(int x, int y) {
        this.x = x;
        this.y = y;
        this.dirty = false;
    }
    /// Run at the end from subclass.
    /// @return true if to remove.
    public boolean update() {
        //setX(x + 1); // Testing

    	/*
        if (dirty) {
            NetLib.dirtyEntities.add(new EntityUpdateMessage(EntityUpdateType.ENTITY_UPDATE, this));
        }
        */
        resetDirty();
        return false;
    }

    public void setX(int x) {
        trackChange(this.x, x);
        this.x = x;
    }

    public void setY(int y) {
        trackChange(this.y, y);
        this.y = y;
    }

    public void resetDirty() {
        dirty = false;
    }

    public void setDirty() {
    	if (!dirty) {
	        dirty = true;
	        NetLib.dirtyEntities.add(new EntityUpdateMessage(EntityUpdateType.ENTITY_UPDATE, this));
    	}
    }

    protected <T> void trackChange(T oldVal, T newVal) {
        if (!Objects.equals(oldVal, newVal))
            setDirty();
    }
    
    protected void onUpdated () {
    	
	}
    
    public void applyUpdate(EntityUpdateMessage update) {
    	
    }

    public static void spawnNetworkEntity(NetworkEntity entity) {
        long uid;
        if (!FreeEntityIDs.isEmpty()) {
            uid = FreeEntityIDs.removeLast();
        }
        else {
            uid = Node.localUid - Node.entityIdCounter++;
        }
        entity.uid = uid;
        NetLib.DHT.put(entity);
        entity.onUpdated();
        NetLib.dirtyEntities.add(new EntitySpawnMessage(entity));
    }

    public static void destroyNetworkEntity(NetworkEntity entity) {
        FreeEntityIDs.add(entity.uid); // The uid is now free again
        NetLib.DHT.remove(entity.uid);
        NetLib.dirtyEntities.add(new EntityUpdateMessage(EntityUpdateType.ENTITY_DELETE, entity));
    }

    public static void destroyNetworkEntity(NetworkEntity entity, Iterator<NetworkEntity> iterator) {
        iterator.remove();
        NetLib.dirtyEntities.add(new EntityUpdateMessage(EntityUpdateType.ENTITY_DELETE, entity));
    }
}
