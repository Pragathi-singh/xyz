
import java.io.*;
import java.net.*;

public class TrigoServer {
    public static void main(String[] args) throws Exception {

        ServerSocket serverSocket = new ServerSocket(5003);

        System.out.println("Trigonometric Server Started.");
        System.out.println("Waiting for client...");

        Socket socket = serverSocket.accept();

        System.out.println("Client connected.");

        BufferedReader in = new BufferedReader(
            new InputStreamReader(socket.getInputStream()));

        PrintWriter out = new PrintWriter(
            socket.getOutputStream(), true);

        while (true) {

            String function = in.readLine();

            if (function == null || function.trim().equalsIgnoreCase("bye"))
                break;

            function = function.trim().toLowerCase();

            String angleInput = in.readLine();

            if (angleInput == null)
                break;

            double angle = Double.parseDouble(angleInput.trim());

            double radians = Math.toRadians(angle);
            double result;

            if (function.equals("sin")) {
                result = Math.sin(radians);
            }
            else if (function.equals("cos")) {
                result = Math.cos(radians);
            }
            else if (function.equals("tan")) {
                result = Math.tan(radians);
            }
            else {
                out.println("Invalid function");
                continue;
            }

            System.out.println("\nFunction: " + function);
            System.out.println("Angle: " + angle + " degrees");
            System.out.println("Result: " + result);

            out.println("Result = " + result);
        }

        System.out.println("\nClient disconnected.");

        socket.close();
        serverSocket.close();
    }
}
