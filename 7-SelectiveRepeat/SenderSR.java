import java.io.*;
import java.net.*;
import java.util.*;

public class SenderSR {
    public static void main(String[] args) throws Exception {

        Scanner sc = new Scanner(System.in);

        System.out.print("Enter number of sequence bits: ");
        int r = sc.nextInt();

        int windowSize = (int)Math.pow(2, r - 1);

        System.out.println("Window Size = " + windowSize);

        System.out.print("Enter total number of frames: ");
        int n = sc.nextInt();

        Socket socket = new Socket("localhost", 3334);
        socket.setSoTimeout(2000);

        BufferedReader in = new BufferedReader(
            new InputStreamReader(socket.getInputStream()));

        PrintWriter out = new PrintWriter(
            socket.getOutputStream(), true);

        int base = 0;
        int nextFrame = 0;

        boolean acked[] = new boolean[n];

        while (base < n) {

            // Send frames within window
            while (nextFrame < base + windowSize && nextFrame < n) {

                System.out.println("Sending Frame " + nextFrame);
                out.println(nextFrame);

                nextFrame++;
            }

            try {
                String response = in.readLine();

                if (response == null)
                    break;

                int ack = Integer.parseInt(response.split(":")[1]);

                System.out.println("ACK received for Frame " + ack);

                acked[ack] = true;

                // Move window forward
                while (base < n && acked[base])
                    base++;
            }
            catch (SocketTimeoutException e) {

                System.out.println("\nTimeout!");

                // Resend only frames without ACK
                for (int i = base; i < nextFrame; i++) {

                    if (!acked[i]) {
                        System.out.println("Resending Frame " + i);
                        out.println(i);
                    }
                }
            }
        }

        out.println("END");

        System.out.println("\nAll frames transmitted successfully.");

        socket.close();
        sc.close();
    }
}