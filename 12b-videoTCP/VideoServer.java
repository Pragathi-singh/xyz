
import java.io.*;
import java.net.*;

public class VideoServer {
    public static void main(String[] args) throws Exception {

        ServerSocket serverSocket = new ServerSocket(5005);

        System.out.println("Video Server Started. Waiting for client...");

        Socket socket = serverSocket.accept();

        System.out.println("Client connected.");

        DataInputStream in = new DataInputStream(
            new BufferedInputStream(socket.getInputStream()));

        DataOutputStream out = new DataOutputStream(
            new BufferedOutputStream(socket.getOutputStream()));

        String fileName = in.readUTF();
        long fileSize = in.readLong();

        File outputFile = new File("received_" + fileName);

        boolean success = false;

        try {
            if (fileSize < 0) {
                throw new IOException("Invalid file size.");
            }

            try (FileOutputStream fileOut =
                new FileOutputStream(outputFile)) {

                byte[] buffer = new byte[4096];

                long remaining = fileSize;

                while (remaining > 0) {

                    int bytesToRead =
                        (int) Math.min(buffer.length, remaining);

                    int bytesRead = in.read(buffer, 0, bytesToRead);

                    if (bytesRead == -1) {
                        throw new EOFException(
                            "Video transfer interrupted.");
                    }

                    fileOut.write(buffer, 0, bytesRead);

                    remaining -= bytesRead;
                }
            }

            success = true;

            System.out.println("Video file received successfully.");
            System.out.println("Saved as: " + outputFile.getName());
            System.out.println("File size: " + fileSize + " bytes");

        } catch (IOException e) {
            System.out.println("Video transfer failed: " + e.getMessage());
        }

        out.writeUTF(success ? "SUCCESS" : "FAILED");
        out.flush();

        socket.close();
        serverSocket.close();
    }
}
