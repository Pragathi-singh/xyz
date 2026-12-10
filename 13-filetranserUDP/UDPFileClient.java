
import java.io.*;
import java.net.*;
import java.util.Scanner;

public class UDPFileClient {

    static final int PORT = 5006;
    static final int CHUNK_SIZE = 1000;
    static final int MAX_RETRIES = 10;

    static DatagramSocket socket;
    static InetAddress serverAddress;

    // Send packet and wait for ACK
    static void sendAndWait(byte[] data, int index, int seq)
            throws IOException {

        for (int attempt = 0; attempt < MAX_RETRIES; attempt++) {

            DatagramPacket packet = new DatagramPacket(
                data, data.length, serverAddress, PORT);

            socket.send(packet);

            try {
                byte[] ackBuffer = new byte[100];

                DatagramPacket ackPacket =
                    new DatagramPacket(ackBuffer, ackBuffer.length);

                socket.receive(ackPacket);

                if (!ackPacket.getAddress().equals(serverAddress)
                    || ackPacket.getPort() != PORT)
                    continue;

                DataInputStream ack = new DataInputStream(
                    new ByteArrayInputStream(
                        ackPacket.getData(), 0, ackPacket.getLength()));

                int type = ack.readUnsignedByte();
                int ackIndex = ack.readInt();
                int ackSeq = ack.readInt();

                if (type == 2 && ackIndex == index && ackSeq == seq)
                    return;

            } catch (SocketTimeoutException e) {
                System.out.println("Timeout. Retrying packet...");
            }
        }

        throw new IOException("No acknowledgement received.");
    }

    // Create file information packet
    static byte[] makeHeader(int index, String name, long size)
            throws IOException {

        ByteArrayOutputStream b = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(b);

        d.writeByte(1);
        d.writeInt(index);
        d.writeUTF(name);
        d.writeLong(size);

        return b.toByteArray();
    }

    // Create data packet
    static byte[] makeData(int index, int seq,
                           byte[] buffer, int length)
            throws IOException {

        ByteArrayOutputStream b = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(b);

        d.writeByte(3);
        d.writeInt(index);
        d.writeInt(seq);
        d.write(buffer, 0, length);

        return b.toByteArray();
    }

    // Send one file
    static void sendFile(String path, int index) throws IOException {

        File file = new File(path);

        if (!file.exists() || !file.isFile()) {
            throw new IOException("File not found: " + path);
        }

        System.out.println("\nSending: " + file.getName());

        // Send filename and file size
        sendAndWait(
            makeHeader(index, file.getName(), file.length()),
            index, -1);

        try (FileInputStream fileIn = new FileInputStream(file)) {

            byte[] buffer = new byte[CHUNK_SIZE];

            int bytesRead;
            int seq = 0;

            while ((bytesRead = fileIn.read(buffer)) != -1) {

                byte[] data =
                    makeData(index, seq, buffer, bytesRead);

                sendAndWait(data, index, seq);

                seq++;
            }
        }

        System.out.println("File sent successfully: " + file.getName());
    }

    public static void main(String[] args) throws Exception {

        Scanner sc = new Scanner(System.in);

        System.out.print("Enter server IP address: ");

        String ip = sc.nextLine().trim();

        serverAddress = InetAddress.getByName(ip);

        System.out.println("Enter one file for each category.");

        System.out.print("Enter script file path: ");
        String script = sc.nextLine().trim();

        System.out.print("Enter text file path: ");
        String text = sc.nextLine().trim();

        System.out.print("Enter audio file path: ");
        String audio = sc.nextLine().trim();

        System.out.print("Enter video file path: ");
        String video = sc.nextLine().trim();

        try (DatagramSocket clientSocket = new DatagramSocket()) {

            socket = clientSocket;

            socket.setSoTimeout(1000);

            sendFile(script, 0);
            sendFile(text, 1);
            sendFile(audio, 2);
            sendFile(video, 3);

            System.out.println("\nAll four files sent successfully.");
        }

        sc.close();
    }
}
