package netlib;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;

public class NetworkEntity implements Serializable {
	private static final long serialVersionUID = 1L;
	private static List<Long> FreeEntityIDs = new ArrayList<>();

	public static void destroyNetworkEntity (final NetworkEntity entity) {
		FreeEntityIDs.add(entity.uid); // The uid is now free again
		NetLib.DHT.remove(entity.uid);
		NetLib.dirtyEntities.add(new EntityUpdateMessage(EntityUpdateType.ENTITY_DELETE, entity));
	}

	public static void destroyNetworkEntity (final NetworkEntity entity, final Iterator<NetworkEntity> iterator) {
		iterator.remove();
		NetLib.dirtyEntities.add(new EntityUpdateMessage(EntityUpdateType.ENTITY_DELETE, entity));
	}

	public static void spawnNetworkEntity (final NetworkEntity entity) {
		long uid;
		if (!FreeEntityIDs.isEmpty()) uid = FreeEntityIDs.removeLast();
		else uid = Node.localUid - Node.entityIdCounter++;
		entity.uid = uid;
		NetLib.DHT.put(entity);
		entity.onUpdated();
		NetLib.dirtyEntities.add(new EntityUpdateMessage(EntityUpdateType.ENTITY_SPAWN, entity));
	}

	protected long uid;
	public int x, y;

	private transient boolean dirty;

	public NetworkEntity (final int x, final int y) {
		this.x = x;
		this.y = y;
		dirty = false;
	}

	protected void onDeleted () {

	}

	protected void onUpdated () {

	}

	public void resetDirty () {
		dirty = false;
	}

	public void setDirty () {
		if (!dirty) {
			dirty = true;
			NetLib.dirtyEntities.add(new EntityUpdateMessage(EntityUpdateType.ENTITY_UPDATE, this));
		}
	}

	public void setX (final int x) {
		trackChange(this.x, x);
		this.x = x;
	}

	public void setY (final int y) {
		trackChange(this.y, y);
		this.y = y;
	}

	protected <T> void trackChange (final T oldVal, final T newVal) {
		if (!dirty && !Objects.equals(oldVal, newVal)) setDirty();
	}

	/// Run at the end from subclass.
	/// @return true if to remove.
	public boolean update () {
		// setX(x + 1); // Testing

		/*
		 * if (dirty) { NetLib.dirtyEntities.add(new EntityUpdateMessage(EntityUpdateType.ENTITY_UPDATE, this)); }
		 */
		resetDirty();
		return false;
	}
}
