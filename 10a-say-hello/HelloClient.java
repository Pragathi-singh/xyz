
import java.io.*;
import java.net.*;
import java.util.Scanner;

public class HelloClient {
    public static void main(String[] args) throws Exception {

        Socket socket = new Socket("localhost", 5000);

        System.out.println("Connected to server.");
        System.out.println("Start communication:");

        BufferedReader input = new BufferedReader(
            new InputStreamReader(socket.getInputStream()));

        PrintWriter output = new PrintWriter(
            socket.getOutputStream(), true);

        Scanner sc = new Scanner(System.in);

        while (true) {

            System.out.print("Client: ");
            String clientMessage = sc.nextLine();

            output.println(clientMessage);

            if (clientMessage.equalsIgnoreCase("bye")) {
                System.out.println("Communication ended.");
                break;
            }

            String serverMessage = input.readLine();

            if (serverMessage == null)
                break;

            System.out.println("Server: " + serverMessage);

            if (serverMessage.equalsIgnoreCase("bye")) {
                System.out.println("Server ended the communication.");
                break;
            }
        }

        sc.close();
        socket.close();
    }
}
