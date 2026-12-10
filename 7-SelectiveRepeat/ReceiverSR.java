import java.io.*;
import java.net.*;

public class ReceiverSR {
    public static void main(String[] args) throws Exception {

        ServerSocket server = new ServerSocket(3334);

        System.out.println("Selective Repeat Receiver Started");
        System.out.println("Waiting for sender...");

        Socket socket = server.accept();

        BufferedReader in = new BufferedReader(
            new InputStreamReader(socket.getInputStream()));

        PrintWriter out = new PrintWriter(
            socket.getOutputStream(), true);

        boolean received[] = new boolean[1000];
        int base = 0;
        boolean firstTime = true;

        while (true) {
            String msg = in.readLine();

            if (msg == null || msg.equals("END"))
                break;

            int frame = Integer.parseInt(msg);

            System.out.println("\nReceived Frame " + frame);

            // Frame 1 is lost once
            if (frame == 1 && firstTime) {
                firstTime = false;
                System.out.println("Frame 1 lost. No ACK sent.");
                continue;
            }

            if (!received[frame]) {
                received[frame] = true;

                if (frame == base)
                    System.out.println("Frame " + frame + " accepted.");
                else
                    System.out.println("Frame " + frame + " accepted and stored in buffer.");
            }

            out.println("ACK:" + frame);
            System.out.println("ACK sent for Frame " + frame);

            // Deliver frames in order
            while (base < received.length && received[base]) {
                System.out.println("Frame " + base + " delivered to upper layer.");
                base++;
            }
        }

        System.out.println("\nTransmission completed.");

        socket.close();
        server.close();
    }
}