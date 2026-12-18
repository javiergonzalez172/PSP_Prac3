package netmonitor.server;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.SocketException;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class UdpBroadcaster implements AutoCloseable {
    private static final int SERVER_UDP_PORT = 6000;
    private final DatagramSocket socket;
    private final ClientRegistry registry;

    public UdpBroadcaster(ClientRegistry registry) throws SocketException {
        this.registry = registry;
        this.socket = new DatagramSocket(SERVER_UDP_PORT);
    }

    public void broadcast(String missatge) {
        byte[] dades = missatge.getBytes(StandardCharsets.UTF_8);
        List<ClientInfo> clients = registry.obtenirCopiaClients();

        synchronized (socket) {
            for (ClientInfo client : clients) {
                try {
                    DatagramPacket packet = new DatagramPacket(
                            dades,
                            dades.length,
                            client.getAddress(),
                            client.getUdpPort()
                    );
                    socket.send(packet);
                } catch (IOException e) {
                    System.err.println("Error enviant notificació UDP a " + client + ": " + e.getMessage());
                }
            }
        }
    }

    @Override
    public void close() {
        synchronized (socket) {
            socket.close();
        }
    }
}