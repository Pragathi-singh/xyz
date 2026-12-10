import java.io.*;
import java.net.*;
import java.util.Scanner;

public class ArithmeticClient {
    public static void main(String[] args) throws Exception {

        Socket socket = new Socket("localhost", 5002);

        BufferedReader in = new BufferedReader(
            new InputStreamReader(socket.getInputStream()));

        PrintWriter out = new PrintWriter(
            socket.getOutputStream(), true);

        Scanner sc = new Scanner(System.in);

        System.out.println("Connected to Arithmetic Server.");
        System.out.println("Start Calculation:\n");

        while (true) {

            System.out.print("Enter first number (or bye): ");
            String first = sc.nextLine();

            out.println(first);

            if (first.equalsIgnoreCase("bye"))
                break;

            System.out.print("Enter second number: ");
            String second = sc.nextLine();

            System.out.print("Enter operator (+, -, *, /): ");
            String operator = sc.nextLine();

            out.println(second);
            out.println(operator);

            System.out.println("\nCalculating...");
            String result = in.readLine();

            System.out.println("Calculation: " + first + " "
                    + operator + " " + second);

            System.out.println("Result from Server: " + result);
            System.out.println("--------------------------------");
        }

        System.out.println("Connection closed.");

        socket.close();
        sc.close();
    }
}