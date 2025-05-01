package netlib;
import java.io.Serializable;
import java.util.UUID;

public class Handshake extends Message {
    public long uid;
    public boolean initiating;

    public Handshake(long uid, boolean initiating) {
        super(MessageHeader.HANDSHAKE);
        this.initiating = initiating;
        this.uid = uid;
    }
}