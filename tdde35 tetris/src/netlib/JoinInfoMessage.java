package netlib;
import java.net.InetAddress;
import java.net.InetSocketAddress;

public class JoinInfoMessage extends Message {
    InetAddress address;
    int port;

    public JoinInfoMessage(InetAddress address, int port) {
        super(MessageHeader.JOIN_INFO);
        this.port = port;
        this.address = address;
    }
}
