package netlib;
import java.io.Serializable;

public class Message implements Serializable {
    public MessageHeader header;
    public Message(MessageHeader header) {
        this.header = header;
    }
}
