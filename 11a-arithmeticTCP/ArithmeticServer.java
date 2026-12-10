import java.io.*;
import java.net.*;

public class ArithmeticServer {
    public static void main(String[] args) throws Exception {

        ServerSocket serverSocket = new ServerSocket(5002);

        System.out.println("Arithmetic Server Started.");
        System.out.println("Waiting for client...");

        Socket socket = serverSocket.accept();

        System.out.println("Client connected.");
        System.out.println("Waiting for calculations...\n");

        BufferedReader in = new BufferedReader(
            new InputStreamReader(socket.getInputStream()));

        PrintWriter out = new PrintWriter(
            socket.getOutputStream(), true);

        while (true) {

            String firstNumber = in.readLine();

            if (firstNumber == null || firstNumber.equalsIgnoreCase("bye"))
                break;

            double a = Double.parseDouble(firstNumber);

            double b = Double.parseDouble(in.readLine());

            String operator = in.readLine();

            System.out.println("Received First Number: " + a);
            System.out.println("Received Second Number: " + b);
            System.out.println("Received Operator: " + operator);

            double result = 0;

            switch (operator) {

                case "+":
                    result = a + b;
                    break;

                case "-":
                    result = a - b;
                    break;

                case "*":
                    result = a * b;
                    break;

                case "/":
                    if (b != 0)
                        result = a / b;
                    else {
                        out.println("Division by zero is not allowed.");
                        System.out.println("Division by zero is not allowed.\n");
                        continue;
                    }
                    break;

                default:
                    out.println("Invalid operator");
                    System.out.println("Invalid operator.\n");
                    continue;
            }

            System.out.println("Calculation: " + a + " " + operator + " " + b);
            System.out.println("Result: " + result);
            System.out.println("--------------------------------");

            out.println("Result = " + result);
        }

        System.out.println("\nClient disconnected.");

        socket.close();
        serverSocket.close();
    }
}