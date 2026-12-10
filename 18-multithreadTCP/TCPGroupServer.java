
import java.io.*;
import java.net.*;

public class TCPGroupServer {

    static PrintWriter[] clients = new PrintWriter[10];
    static int clientId = 1;

    public static void main(String[] args) throws Exception {

        ServerSocket server = new ServerSocket(5000);

        System.out.println("TCP Group Server Started!");
        System.out.println("Waiting for clients...");

        while (true) {

            Socket socket = server.accept();

            int id = clientId++;

            BufferedReader input = new BufferedReader(
                new InputStreamReader(socket.getInputStream()));

            PrintWriter output = new PrintWriter(
                socket.getOutputStream(), true);

            if (id >= clients.length) {
                output.println("Server is full.");
                socket.close();
                continue;
            }

            clients[id] = output;

            output.println("Welcome! You are Client " + id);

            System.out.println("Client " + id + " joined the server.");

            // Create a separate thread for each client
            Thread t = new Thread(() -> {

                try {
                    String message;

                    while ((message = input.readLine()) != null) {

                        String broadcast = "Client " + id + ": " + message;

                        System.out.println("Broadcasting: " + broadcast);

                        synchronized (clients) {

                            for (int i = 1; i < clients.length; i++) {

                                if (clients[i] != null && i != id) {
                                    clients[i].println(broadcast);
                                }
                            }
                        }
                    }

                } catch (IOException e) {
                    System.out.println("Client " + id + " disconnected.");
                }

                finally {
                    clients[id] = null;

                    try {
                        socket.close();
                    } catch (IOException e) {
                        // Connection closed
                    }
                }
            });

            t.start();
        }
    }
}
