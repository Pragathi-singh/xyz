
import java.net.*;
import java.util.Scanner;

public class UDPGroupClient {

    public static void main(String[] args) throws Exception {

        DatagramSocket socket = new DatagramSocket(0);

        InetAddress serverIP =
            InetAddress.getByName("localhost");

        int serverPort = 5000;

        Scanner sc = new Scanner(System.in);

        System.out.print("Enter your Name: ");
        String name = sc.nextLine();

        System.out.println("Welcome to UDP Group Chat, " + name + "!");

        // Thread to receive messages
        Thread receiver = new Thread(() -> {

            try {
                byte[] buffer = new byte[1024];

                while (true) {

                    DatagramPacket packet =
                        new DatagramPacket(buffer, buffer.length);

                    socket.receive(packet);

                    String msg = new String(
                        packet.getData(), 0, packet.getLength()
                    );

                    System.out.println(msg);
                }

            } catch (Exception e) {
                System.out.println("Receiver stopped.");
            }
        });

        receiver.start();

        // Main thread to send messages
        while (true) {

            String msg = sc.nextLine();

            if (msg.equalsIgnoreCase("exit")) {
                socket.close();
                break;
            }

            String finalMsg = name + ": " + msg;

            byte[] data = finalMsg.getBytes();

            DatagramPacket packet = new DatagramPacket(
                data, data.length, serverIP, serverPort
            );

            socket.send(packet);
        }

        sc.close();
    }
}
