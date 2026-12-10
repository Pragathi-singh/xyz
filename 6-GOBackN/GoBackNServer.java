import java.io.*;
import java.net.*;

public class GoBackNServer {
    public static void main(String[] args) throws Exception {

        ServerSocket server = new ServerSocket(5001);

        System.out.println("Go-Back-N Receiver Started");
        System.out.println("Waiting for sender...");

        Socket socket = server.accept();

        BufferedReader in = new BufferedReader(
            new InputStreamReader(socket.getInputStream()));

        PrintWriter out = new PrintWriter(
            socket.getOutputStream(), true);

        int expectedFrame = 0;

        int dropFrame = 1;
        boolean dropped = false;

        while (true) {
            String msg = in.readLine();

            if (msg == null || msg.equals("END"))
                break;

            String[] parts = msg.split("\\|", 2);

            int frame = Integer.parseInt(parts[0]);
            String data = parts[1];

            System.out.println("\nReceived Frame " + frame + " : " + data);

            // Simulate loss of one frame
            if (frame == dropFrame && !dropped) {
                System.out.println("Frame " + frame + " lost!");
                dropped = true;
                continue;
            }

            if (frame == expectedFrame) {
                System.out.println("Frame accepted.");

                out.println("ACK|" + frame);
                expectedFrame++;
            }
            else {
                System.out.println("Out-of-order frame.");
                System.out.println("Expected Frame: " + expectedFrame);

                out.println("ACK|" + (expectedFrame - 1));
            }
        }

        System.out.println("\nTransmission completed.");

        socket.close();
        server.close();
    }
}