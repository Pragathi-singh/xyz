
import java.io.*;
import java.net.*;
import java.util.Scanner;

public class HelloServer {
    public static void main(String[] args) throws Exception {

        ServerSocket serverSocket = new ServerSocket(5000);

        System.out.println("Server started.");
        System.out.println("Waiting for client...");

        Socket socket = serverSocket.accept();

        System.out.println("Client connected.");
        System.out.println("Start communication:");

        BufferedReader input = new BufferedReader(
            new InputStreamReader(socket.getInputStream()));

        PrintWriter output = new PrintWriter(
            socket.getOutputStream(), true);

        Scanner sc = new Scanner(System.in);

        while (true) {

            String clientMessage = input.readLine();

            if (clientMessage == null)
                break;

            System.out.println("Client: " + clientMessage);

            if (clientMessage.equalsIgnoreCase("bye")) {
                System.out.println("Client ended the communication.");
                break;
            }

            System.out.print("Server: ");
            String serverMessage = sc.nextLine();

            output.println(serverMessage);

            if (serverMessage.equalsIgnoreCase("bye")) {
                System.out.println("Communication ended.");
                break;
            }
        }

        sc.close();
        socket.close();
        serverSocket.close();
    }
}
