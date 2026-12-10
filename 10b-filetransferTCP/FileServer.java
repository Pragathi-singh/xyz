
import java.io.*;
import java.net.*;

public class FileServer {
    public static void main(String[] args) throws Exception {

        ServerSocket serverSocket = new ServerSocket(5001);

        System.out.println("File Server Started.");
        System.out.println("Waiting for client...");

        Socket socket = serverSocket.accept();

        System.out.println("Client connected.");

        DataInputStream input = new DataInputStream(
            new BufferedInputStream(socket.getInputStream()));

        DataOutputStream output = new DataOutputStream(
            new BufferedOutputStream(socket.getOutputStream()));

        try {
            String fileName = input.readUTF();
            long fileSize = input.readLong();

            System.out.println("File name: " + fileName);
            System.out.println("File size: " + fileSize + " bytes");

            FileOutputStream fileOutput =
                new FileOutputStream("received_" + fileName);

            byte[] buffer = new byte[4096];
            long totalReceived = 0;

            while (totalReceived < fileSize) {

                int bytesToRead = (int)Math.min(
                    buffer.length, fileSize - totalReceived);

                int bytesRead = input.read(buffer, 0, bytesToRead);

                if (bytesRead == -1)
                    break;

                fileOutput.write(buffer, 0, bytesRead);
                totalReceived += bytesRead;

                System.out.println("Received: " + totalReceived +
                    "/" + fileSize + " bytes");
            }

            fileOutput.close();

            if (totalReceived == fileSize) {
                System.out.println("File received successfully.");
                output.writeUTF("SUCCESS");
                output.flush();
            }
            else {
                System.out.println("File transfer incomplete.");
                output.writeUTF("FAILED");
                output.flush();
            }

        } catch (EOFException e) {
            System.out.println("Client disconnected before completing transfer.");
        }

        socket.close();
        serverSocket.close();

        System.out.println("Connection closed.");
    }
}
