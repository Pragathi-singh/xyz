
import java.io.*;
import java.net.*;
import java.util.Scanner;

public class FileClient {
    public static void main(String[] args) throws Exception {

        Socket socket = new Socket("localhost", 5001);

        System.out.println("Connected to File Server.");

        DataOutputStream output = new DataOutputStream(
            new BufferedOutputStream(socket.getOutputStream()));

        DataInputStream input = new DataInputStream(
            new BufferedInputStream(socket.getInputStream()));

        Scanner sc = new Scanner(System.in);

        System.out.print("Enter text/document file name: ");
        String fileName = sc.nextLine();

        File file = new File(fileName);

        // Check whether file exists
        if (!file.exists()) {
            System.out.println("File does not exist.");
            socket.close();
            sc.close();
            return;
        }

        // Check file type
        String lowerName = file.getName().toLowerCase();

        boolean allowed = lowerName.endsWith(".txt")
            || lowerName.endsWith(".md")
            || lowerName.endsWith(".csv")
            || lowerName.endsWith(".html")
            || lowerName.endsWith(".xml")
            || lowerName.endsWith(".json")
            || lowerName.endsWith(".java")
            || lowerName.endsWith(".c")
            || lowerName.endsWith(".cpp")
            || lowerName.endsWith(".py")
            || lowerName.endsWith(".pdf")
            || lowerName.endsWith(".doc")
            || lowerName.endsWith(".docx");

        if (!allowed) {
            System.out.println("Only text/document files are allowed.");
            socket.close();
            sc.close();
            return;
        }

        // Send file name
        output.writeUTF(file.getName());

        // Send file size
        output.writeLong(file.length());

        output.flush();

        System.out.println("Sending file: " + file.getName());
        System.out.println("File size: " + file.length() + " bytes");

        FileInputStream fileInput = new FileInputStream(file);

        byte[] buffer = new byte[4096];

        int bytesRead;
        long totalSent = 0;

        // Send file data
        while ((bytesRead = fileInput.read(buffer)) != -1) {

            output.write(buffer, 0, bytesRead);

            totalSent += bytesRead;

            System.out.println("Sent: " + totalSent +
                "/" + file.length() + " bytes");
        }

        output.flush();
        fileInput.close();

        // Receive confirmation from server
        String response = input.readUTF();

        if (response.equals("SUCCESS")) {
            System.out.println("File transferred successfully.");
            System.out.println("Server confirmed the transfer.");
        }
        else {
            System.out.println("File transfer failed.");
        }

        socket.close();
        sc.close();

        System.out.println("Connection closed.");
    }
}
