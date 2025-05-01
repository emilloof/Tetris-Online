package netlib;
public class JoinResponseMessage extends Message {
    long sourceID;
    long assignedID;

    public JoinResponseMessage(long sourceID, long assignedID) {
        super(MessageHeader.JOIN_RESPONSE);
        this.sourceID = sourceID;
        this.assignedID = assignedID;
    }
}
