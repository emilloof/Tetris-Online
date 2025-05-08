package netlib;
public class EntityUpdateMessage extends Message {
	long entity_uid;
    int updateEvent;

    public EntityUpdateMessage(long entity_uid, int updateEvent) {
        super(MessageHeader.ENTITY_UPDATE);
        this.updateEvent = updateEvent;
        this.entity_uid = entity_uid;
    }
}
