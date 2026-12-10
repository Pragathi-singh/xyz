
import java.io.*;
import java.net.*;
import java.util.Scanner;

public class AudioClient {
    public static void main(String[] args) throws Exception {

        Scanner sc = new Scanner(System.in);

        System.out.print("Enter audio file name: ");

        String fileName = sc.nextLine();

        File file = new File(fileName);

        if (!file.exists() || !file.isFile()) {
            System.out.println("Audio file not found.");
            sc.close();
            return;
        }

        String name = file.getName().toLowerCase();

        if (!(name.endsWith(".mp3") ||
              name.endsWith(".wav") ||
              name.endsWith(".aac") ||
              name.endsWith(".m4a") ||
              name.endsWith(".ogg") ||
              name.endsWith(".oga") ||
              name.endsWith(".opus") ||
              name.endsWith(".flac") ||
              name.endsWith(".wma") ||
              name.endsWith(".aiff") ||
              name.endsWith(".aif") ||
              name.endsWith(".amr") ||
              name.endsWith(".mid") ||
              name.endsWith(".midi") ||
              name.endsWith(".ac3") ||
              name.endsWith(".ape") ||
              name.endsWith(".au") ||
              name.endsWith(".caf") ||
              name.endsWith(".mka") ||
              name.endsWith(".weba") ||
              name.endsWith(".ra") ||
              name.endsWith(".mp2") ||
              name.endsWith(".3ga"))) {

            System.out.println("Please select a supported audio file.");
            sc.close();
            return;
        }

        try (
            Socket socket = new Socket("localhost", 5004);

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

            System.out.println("Audio file sent successfully.");

            String response = in.readUTF();

            if (response.equals("SUCCESS")) {
                System.out.println("Server: Audio received successfully.");
            }
            else {
                System.out.println("Server: Audio transfer failed.");
            }
        }

        sc.close();
    }
}
