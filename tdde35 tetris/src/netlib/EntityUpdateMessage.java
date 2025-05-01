package netlib;
public class EntityUpdateMessage extends Message {
    /*
    NetworkEntity[] spawnedEntities;
    Long[] deletedEntities;
    NetworkEntity[] updatedEntities;
     */
    NetworkEntity entity;
    EntityUpdateType updateType;

    public EntityUpdateMessage(EntityUpdateType updateType, NetworkEntity entity) {
        super(MessageHeader.ENTITY_UPDATE);
        /*
        this.spawnedEntities = spawned;
        this.deletedEntities = deleted;
        this.updatedEntities = updated;
         */
        this.updateType = updateType;
        this.entity = entity;
    }
}
