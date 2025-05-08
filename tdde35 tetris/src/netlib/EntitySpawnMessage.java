package netlib;

public class EntitySpawnMessage extends Message {
	NetworkEntity entity;

    public EntitySpawnMessage(NetworkEntity entity) {
        super(MessageHeader.ENTITY_SPAWN);
        this.entity = entity;
    }
}
