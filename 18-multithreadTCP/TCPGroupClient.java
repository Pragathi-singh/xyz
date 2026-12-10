
import java.io.*;
import java.net.*;
import java.util.Scanner;

public class TCPGroupClient {

    public static void main(String[] args) throws Exception {

        Socket socket = new Socket("localhost", 5000);

        BufferedReader input = new BufferedReader(
            new InputStreamReader(socket.getInputStream()));

        PrintWriter output = new PrintWriter(
            socket.getOutputStream(), true);

        Scanner sc = new Scanner(System.in);

        // Thread to receive messages
        Thread receiver = new Thread(() -> {

            try {
                String message;

                while ((message = input.readLine()) != null) {
                    System.out.println(message);
                }

            } catch (IOException e) {
                System.out.println("Connection closed.");
            }
        });

        receiver.start();

        // Main thread sends messages
        while (true) {

            String message = sc.nextLine();

            if (message.equalsIgnoreCase("exit")) {
                break;
            }

            output.println(message);
        }

        socket.close();
        sc.close();
    }
}
