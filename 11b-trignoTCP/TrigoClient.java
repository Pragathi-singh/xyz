
import java.io.*;
import java.net.*;
import java.util.Scanner;

public class TrigoClient {
    public static void main(String[] args) throws Exception {

        Socket socket = new Socket("localhost", 5003);

        System.out.println("Connected to Trigonometric Server.");

        BufferedReader in = new BufferedReader(
            new InputStreamReader(socket.getInputStream()));

        PrintWriter out = new PrintWriter(
            socket.getOutputStream(), true);

        Scanner sc = new Scanner(System.in);

        while (true) {

            System.out.print("\nEnter function (sin/cos/tan) or bye: ");
            String function = sc.nextLine().trim();

            if (function.equalsIgnoreCase("bye")) {
                out.println("bye");
                break;
            }

            System.out.print("Enter angle in degrees: ");
            String angle = sc.nextLine().trim();

            out.println(function);
            out.println(angle);

            String result = in.readLine();

            System.out.println("Server: " + result);
            System.out.println("--------------------------");
        }

        socket.close();
        sc.close();

        System.out.println("Connection closed.");
    }
}
