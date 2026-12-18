package netmonitor;

import netmonitor.server.ClientInfo;
import netmonitor.server.ClientRegistry;
import netmonitor.server.UdpBroadcaster;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;

public class TestMain {
    public static void main(String[] args) {
        ClientRegistry registry = new ClientRegistry();

        try (DatagramSocket receptorProva = new DatagramSocket(0);
             UdpBroadcaster broadcaster = new UdpBroadcaster(registry))
        {
            receptorProva.setSoTimeout(3000); // Temps màxim d'espera de 3 segons

            InetAddress localhost = InetAddress.getByName("127.0.0.1");
            int portProva = receptorProva.getLocalPort();

            // 1. Afegim un client fictici al registre
            ClientInfo clientFictici = new ClientInfo(localhost, portProva);
            registry.registrarClient(clientFictici);

            System.out.println("Clients registrats: " + registry.getTotalClients());
            System.out.println("Enviant notificació UDP a " + clientFictici + "...");

            // 2. Enviem el broadcast UDP
            broadcaster.broadcast("NEW_CLIENT|127.0.0.1 s'ha connectat");

            // 3. Verifiquem que el datagrama arriba correctament
            byte[] buffer = new byte[1024];
            DatagramPacket packetRebut = new DatagramPacket(buffer, buffer.length);
            receptorProva.receive(packetRebut);

            String textRebut = new String(
                    packetRebut.getData(),
                    0,
                    packetRebut.getLength(),
                    StandardCharsets.UTF_8
            );
            System.out.println("Paquet rebut correctament des del port " + packetRebut.getPort() + ": " + textRebut);

            // 4. Provem l'eliminació del client
            registry.eliminarClient(clientFictici);
            System.out.println("Clients després d'eliminar: " + registry.getTotalClients());

        } catch (Exception e) {
            System.err.println("Error a la prova de la Fita 1: " + e.getMessage());
            e.printStackTrace();
        }
    }
}