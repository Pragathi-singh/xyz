
import java.io.*;
import java.net.*;
import java.util.*;

public class OneBitARQClient {
    public static void main(String[] args) throws Exception {

        Scanner sc = new Scanner(System.in);

        Socket socket = new Socket("localhost", 5000);
        socket.setSoTimeout(5000);

        BufferedReader in = new BufferedReader(
            new InputStreamReader(socket.getInputStream()));

        PrintWriter out = new PrintWriter(
            socket.getOutputStream(), true);

        System.out.print("Enter number of frames: ");
        int n = sc.nextInt();
        sc.nextLine();

        int seq = 0;

        for (int i = 1; i <= n; i++) {

            System.out.print("Enter data for Frame " + i + ": ");
            String data = sc.nextLine();

            boolean ack = false;

            while (!ack) {

                System.out.println("Sending Frame " + i +
                                   " with sequence bit " + seq);

                out.println(seq + "|" + data);

                try {
                    String response = in.readLine();

                    if (response == null)
                        break;

                    int ackBit = Integer.parseInt(
                        response.split("\\|")[1]);

                    if (ackBit == seq) {
                        System.out.println("ACK " + ackBit + " received.");
                        ack = true;
                    }
                    else {
                        System.out.println("Incorrect ACK. Retransmitting...");
                    }
                }
                catch (SocketTimeoutException e) {
                    System.out.println("TIMEOUT! Retransmitting Frame " + i);
                }
            }

            if (!ack)
                break;

            seq = 1 - seq;
        }

        out.println("END");

        System.out.println("\nAll frames transmitted.");

        socket.close();
        sc.close();
    }
}
