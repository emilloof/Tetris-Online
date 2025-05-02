package netlib;
public class JoinResponseMessage extends Message {
    long sourceID;
    long assignedID;
    int playerNr;

    public JoinResponseMessage(int playerNr, long sourceID, long assignedID) {
        super(MessageHeader.JOIN_RESPONSE);
        this.sourceID = sourceID;
        this.assignedID = assignedID;
        this.playerNr = playerNr;
    }
}
