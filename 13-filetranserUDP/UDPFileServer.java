
import java.io.*;
import java.net.*;

public class UDPFileServer {

    static final int PORT = 5006;
    static final int BUFFER_SIZE = 1200;

    // Create ACK packet
    static void sendAck(DatagramSocket socket,
                        InetAddress address, int port,
                        int index, int seq) throws IOException {

        ByteArrayOutputStream b = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(b);

        d.writeByte(2);
        d.writeInt(index);
        d.writeInt(seq);

        byte[] data = b.toByteArray();

        DatagramPacket packet =
            new DatagramPacket(data, data.length, address, port);

        socket.send(packet);
    }

    public static void main(String[] args) throws Exception {

        DatagramSocket socket = new DatagramSocket(PORT);

        System.out.println("UDP File Server Started on port " + PORT);

        try {
            // Receive four files
            for (int fileNo = 0; fileNo < 4; fileNo++) {

                byte[] buffer = new byte[BUFFER_SIZE];

                DatagramPacket packet =
                    new DatagramPacket(buffer, buffer.length);

                socket.receive(packet);

                DataInputStream in = new DataInputStream(
                    new ByteArrayInputStream(
                        packet.getData(), 0, packet.getLength()));

                int type = in.readUnsignedByte();
                int index = in.readInt();

                if (type != 1 || index != fileNo) {
                    throw new IOException("Unexpected file information.");
                }

                String fileName = new File(in.readUTF()).getName();
                long fileSize = in.readLong();

                if (fileSize < 0) {
                    throw new IOException("Invalid file size.");
                }

                InetAddress clientAddress = packet.getAddress();
                int clientPort = packet.getPort();

                // Acknowledge file information
                sendAck(socket, clientAddress, clientPort, index, -1);

                File outputFile = new File("received_" + fileName);

                System.out.println("\nReceiving: " + fileName);

                long remaining = fileSize;
                int expectedSeq = 0;

                try (FileOutputStream fileOut =
                    new FileOutputStream(outputFile)) {

                    while (remaining > 0) {

                        DatagramPacket dataPacket =
                            new DatagramPacket(new byte[BUFFER_SIZE],
                                               BUFFER_SIZE);

                        socket.receive(dataPacket);

                        DataInputStream dataIn = new DataInputStream(
                            new ByteArrayInputStream(
                                dataPacket.getData(), 0,
                                dataPacket.getLength()));

                        int dataType = dataIn.readUnsignedByte();
                        int dataIndex = dataIn.readInt();
                        int seq = dataIn.readInt();

                        if (dataType != 3 || dataIndex != index)
                            continue;

                        if (!dataPacket.getAddress().equals(clientAddress)
                            || dataPacket.getPort() != clientPort)
                            continue;

                        // Duplicate packet
                        if (seq < expectedSeq) {
                            sendAck(socket, clientAddress, clientPort,
                                    index, seq);
                            continue;
                        }

                        // Ignore out-of-order packet
                        if (seq != expectedSeq)
                            continue;

                        int dataLength = dataPacket.getLength() - 9;

                        if (dataLength <= 0 || dataLength > remaining) {
                            throw new IOException("Invalid data packet.");
                        }

                        fileOut.write(dataPacket.getData(),
                                      dataPacket.getOffset() + 9,
                                      dataLength);

                        remaining -= dataLength;

                        // Send ACK
                        sendAck(socket, clientAddress, clientPort,
                                index, seq);

                        expectedSeq++;
                    }
                }

                System.out.println("Saved: " + outputFile.getName());
                System.out.println("Size: " + fileSize + " bytes");
            }

            System.out.println("\nAll four files received successfully.");

        } finally {
            socket.close();
        }
    }
}
