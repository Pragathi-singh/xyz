
import java.io.*;
import java.net.*;
import java.util.Scanner;

public class VideoClient {
    public static void main(String[] args) throws Exception {

        Scanner sc = new Scanner(System.in);

        System.out.print("Enter video file name: ");

        String fileName = sc.nextLine();

        File file = new File(fileName);

        if (!file.exists() || !file.isFile()) {
            System.out.println("Video file not found.");
            sc.close();
            return;
        }

        String name = file.getName().toLowerCase();

        if (!(name.endsWith(".mp4") ||
              name.endsWith(".avi") ||
              name.endsWith(".mkv") ||
              name.endsWith(".mov") ||
              name.endsWith(".wmv") ||
              name.endsWith(".flv") ||
              name.endsWith(".webm") ||
              name.endsWith(".mpeg") ||
              name.endsWith(".mpg") ||
              name.endsWith(".m4v") ||
              name.endsWith(".3gp") ||
              name.endsWith(".3g2") ||
              name.endsWith(".ts") ||
              name.endsWith(".mts") ||
              name.endsWith(".m2ts") ||
              name.endsWith(".vob") ||
              name.endsWith(".ogv") ||
              name.endsWith(".rm") ||
              name.endsWith(".rmvb") ||
              name.endsWith(".asf") ||
              name.endsWith(".f4v") ||
              name.endsWith(".divx") ||
              name.endsWith(".yuv"))) {

            System.out.println("Please select a supported video file.");
            sc.close();
            return;
        }

        try (
            Socket socket = new Socket("localhost", 5005);

            DataOutputStream out = new DataOutputStream(
                new BufferedOutputStream(socket.getOutputStream()));

            DataInputStream in = new DataInputStream(
                new BufferedInputStream(socket.getInputStream()));

            FileInputStream fileIn = new FileInputStream(file)
        ) {

            out.writeUTF(file.getName());
            out.writeLong(file.length());

            byte[] buffer = new byte[4096];

            int bytesRead;

            while ((bytesRead = fileIn.read(buffer)) != -1) {
                out.write(buffer, 0, bytesRead);
            }

            out.flush();

            System.out.println("Video file sent. Waiting for response...");

            String response = in.readUTF();

            if (response.equals("SUCCESS")) {
                System.out.println("Video transferred successfully.");
            }
            else {
                System.out.println("Video transfer failed.");
            }
        }

        sc.close();
    }
}
