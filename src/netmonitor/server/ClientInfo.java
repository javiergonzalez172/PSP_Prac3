package netmonitor.server;

import java.net.InetAddress;

public class ClientInfo {
    private final InetAddress address;
    private final int udpPort;

    public ClientInfo(InetAddress address, int udpPort) {
        this.address = address;
        this.udpPort = udpPort;
    }

    public InetAddress getAddress() {
        return address;
    }

    public int getUdpPort() {
        return udpPort;
    }
}