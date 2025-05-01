package netlib;
public class JoinRequestMessage extends Message {
    int serverPort;

    public JoinRequestMessage(int serverPort) {
        super(MessageHeader.JOIN_REQUEST);
        this.serverPort = serverPort;
    }
}
