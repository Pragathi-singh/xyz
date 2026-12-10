import java.io.*;
import java.net.*;
import java.util.*;

public class GoBackNClient {
    public static void main(String[] args) throws Exception {

        Scanner sc = new Scanner(System.in);

        Socket socket = new Socket("localhost", 5001);
        socket.setSoTimeout(5000);

        BufferedReader in = new BufferedReader(
            new InputStreamReader(socket.getInputStream()));

        PrintWriter out = new PrintWriter(
            socket.getOutputStream(), true);

        System.out.print("Enter number of frames: ");
        int n = sc.nextInt();
        sc.nextLine();

        System.out.print("Enter number of sequence bits: ");
        int m = sc.nextInt();
        sc.nextLine();

        int windowSize = (1 << m) - 1;

        System.out.println("\nWindow Size = " + windowSize);

        String[] data = new String[n];

        for (int i = 0; i < n; i++) {
            System.out.print("Enter data for Frame " + i + ": ");
            data[i] = sc.nextLine();
        }

        int base = 0;
        int nextFrame = 0;

        while (base < n) {

            // Send frames within the window
            while (nextFrame < n && nextFrame < base + windowSize) {

                System.out.println("Sending Frame " + nextFrame);
                out.println(nextFrame + "|" + data[nextFrame]);

                nextFrame++;
            }

            try {
                while (base < nextFrame) {

                    String response = in.readLine();

                    if (response == null)
                        break;

                    int ack = Integer.parseInt(
                        response.split("\\|")[1]);

                    System.out.println("ACK received for Frame " + ack);

                    if (ack >= base)
                        base = ack + 1;
                }
            }
            catch (SocketTimeoutException e) {

                System.out.println("\nTIMEOUT!");

                System.out.println(
                    "Go-Back-N: Retransmitting from Frame " + base);

                // Retransmit all outstanding frames
                for (int i = base; i < nextFrame; i++) {

                    System.out.println("Retransmitting Frame " + i);
                    out.println(i + "|" + data[i]);
                }
            }
        }

        out.println("END");

        System.out.println("\nAll frames transmitted successfully.");

        socket.close();
        sc.close();
    }
}