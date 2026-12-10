
import java.io.*;
import java.net.*;

public class OneBitARQServer {
    public static void main(String[] args) throws Exception {

        ServerSocket server = new ServerSocket(5000);

        System.out.println("1-Bit ARQ Receiver Started");
        System.out.println("Waiting for sender...");

        Socket socket = server.accept();

        BufferedReader in = new BufferedReader(
            new InputStreamReader(socket.getInputStream()));

        PrintWriter out = new PrintWriter(
            socket.getOutputStream(), true);

        int expectedBit = 0;

        while (true) {
            String msg = in.readLine();

            if (msg == null || msg.equals("END"))
                break;

            String[] parts = msg.split("\\|", 2);

            int seq = Integer.parseInt(parts[0]);
            String data = parts[1];

            System.out.println("\nReceived Frame: " + data);
            System.out.println("Sequence Bit: " + seq);

            if (seq == expectedBit) {
                System.out.println("Frame accepted.");

                out.println("ACK|" + seq);

                expectedBit = 1 - expectedBit;
            }
            else {
                System.out.println("Duplicate frame received.");

                out.println("ACK|" + (1 - expectedBit));
            }
        }

        System.out.println("\nTransmission completed.");

        socket.close();
        server.close();
    }
}
