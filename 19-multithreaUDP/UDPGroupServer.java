
import java.net.*;
import java.util.ArrayList;

public class UDPGroupServer {

    static ArrayList<SocketAddress> clients = new ArrayList<>();

    public static void main(String[] args) throws Exception {

        DatagramSocket server = new DatagramSocket(5000);

        System.out.println("UDP Group Server Started!");

        byte[] buffer = new byte[1024];

        while (true) {

            DatagramPacket packet =
                new DatagramPacket(buffer, buffer.length);

            server.receive(packet);

            String msg = new String(
                packet.getData(), 0, packet.getLength()
            );

            SocketAddress sender = packet.getSocketAddress();

            // Add new client
            if (!clients.contains(sender)) {
                clients.add(sender);
                System.out.println("New Client Joined: " + sender);
            }

            System.out.println("Received: " + msg);

            byte[] data = msg.getBytes();

            // Send message to other clients
            for (SocketAddress client : clients) {

                if (!client.equals(sender)) {

                    DatagramPacket sendPacket =
                        new DatagramPacket(data, data.length, client);

                    server.send(sendPacket);
                }
            }
        }
    }
}
