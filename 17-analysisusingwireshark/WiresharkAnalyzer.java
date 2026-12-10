
import java.nio.file.*;
import java.util.*;

public class WiresharkAnalyzer {

    // Read 2 bytes
    static int readShort(byte[] b, int p, boolean little) {
        int a = b[p] & 255;
        int c = b[p + 1] & 255;

        if (little)
            return a | (c << 8);

        return (a << 8) | c;
    }

    // Read 4 bytes
    static long readNumber(byte[] b, int p, boolean little) {
        long a = b[p] & 255L;
        long c = b[p + 1] & 255L;
        long d = b[p + 2] & 255L;
        long e = b[p + 3] & 255L;

        if (little)
            return a | (c << 8) | (d << 16) | (e << 24);

        return (a << 24) | (c << 16) | (d << 8) | e;
    }

    // Convert bytes into MAC address
    static String getMAC(byte[] b, int p) {
        return String.format("%02X:%02X:%02X:%02X:%02X:%02X",
            b[p] & 255, b[p + 1] & 255, b[p + 2] & 255,
            b[p + 3] & 255, b[p + 4] & 255, b[p + 5] & 255);
    }

    // Convert bytes into IP address
    static String getIP(byte[] b, int p) {
        return (b[p] & 255) + "." +
               (b[p + 1] & 255) + "." +
               (b[p + 2] & 255) + "." +
               (b[p + 3] & 255);
    }

    // Analyse one packet
    static void analyze(byte[] b, int n, int no) {

        if (n < 14)
            return;

        System.out.println("\n--- PACKET " + no + " ---");

        // ETHERNET LAYER
        System.out.println("1. ETHERNET LAYER");

        System.out.println("Destination MAC: " + getMAC(b, 0));
        System.out.println("Source MAC: " + getMAC(b, 6));

        int type = readShort(b, 12, false);
        System.out.printf("EtherType: 0x%04X%n", type);

        int start = 14;

        // Check VLAN
        if (type == 0x8100 || type == 0x88A8) {
            if (n < 18)
                return;

            type = readShort(b, 16, false);
            start = 18;
        }

        // Check IPv4
        if (type != 0x0800 || n < start + 20) {
            System.out.println("Non-IPv4 packet; transport details skipped.");
            return;
        }

        // IP LAYER
        int version = (b[start] >> 4) & 15;
        int headerLength = (b[start] & 15) * 4;

        if (version != 4 || headerLength < 20 ||
            n < start + headerLength) {
            System.out.println("Invalid IPv4 header.");
            return;
        }

        int protocol = b[start + 9] & 255;

        System.out.println("\n2. IP LAYER");
        System.out.println("Version: " + version);
        System.out.println("Header Length: " + headerLength + " bytes");
        System.out.println("TTL: " + (b[start + 8] & 255));
        System.out.println("Source IP: " + getIP(b, start + 12));
        System.out.println("Destination IP: " + getIP(b, start + 16));
        System.out.println("Protocol Number: " + protocol);

        int t = start + headerLength;

        // Skip later IP fragments
        int fragment = readShort(b, start + 6, false);

        if ((fragment & 0x1FFF) != 0) {
            System.out.println("Transport header skipped.");
            return;
        }

        // TCP LAYER
        if (protocol == 6 && n >= t + 20) {

            int tcpLength = ((b[t + 12] >> 4) & 15) * 4;

            if (tcpLength < 20 || n < t + tcpLength) {
                System.out.println("Invalid TCP header.");
                return;
            }

            System.out.println("\n3. TCP LAYER");
            System.out.println("Source Port: " +
                readShort(b, t, false));
            System.out.println("Destination Port: " +
                readShort(b, t + 2, false));
            System.out.println("Sequence Number: " +
                readNumber(b, t + 4, false));
            System.out.println("TCP Header Length: " +
                tcpLength + " bytes");
        }

        // UDP LAYER
        else if (protocol == 17 && n >= t + 8) {

            System.out.println("\n3. UDP LAYER");
            System.out.println("Source Port: " +
                readShort(b, t, false));
            System.out.println("Destination Port: " +
                readShort(b, t + 2, false));
            System.out.println("UDP Length: " +
                readShort(b, t + 4, false));
        }

        else {
            System.out.println(
                "Transport protocol: Other or incomplete packet.");
        }
    }

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        try {

            System.out.print("Enter full path of PCAPNG file: ");
            String file = sc.nextLine().trim();

            byte[] data = Files.readAllBytes(Paths.get(file));

            // Check PCAPNG file
            if (data.length < 12 ||
                data[0] != 0x0A || data[1] != 0x0D ||
                data[2] != 0x0D || data[3] != 0x0A) {

                System.out.println("Invalid PCAPNG file.");
                return;
            }

            int pos = 0;
            int packetNo = 0;

            int ethernet = 0;
            int ipv4 = 0;
            int tcp = 0;
            int udp = 0;

            boolean little = true;
            int linkType = -1;

            // Read all blocks in the file
            while (pos + 12 <= data.length) {

                // Check section header
                if ((data[pos] & 255) == 10 &&
                    (data[pos + 1] & 255) == 13 &&
                    (data[pos + 2] & 255) == 13 &&
                    (data[pos + 3] & 255) == 10) {

                    // Check byte order
                    if (data[pos + 8] == 0x4D)
                        little = true;
                    else if (data[pos + 8] == 0x1A)
                        little = false;
                    else
                        break;

                    long size = readNumber(data, pos + 4, little);

                    if (size < 28 || size > data.length - pos)
                        break;

                    pos += (int) size;
                    linkType = -1;

                    continue;
                }

                int blockType = (int) readNumber(data, pos, little);
                long blockSize = readNumber(data, pos + 4, little);

                if (blockSize < 12 || blockSize > data.length - pos)
                    break;

                int len = (int) blockSize;

                // Interface Description Block
                if (blockType == 1 && len >= 20) {

                    linkType = readShort(data, pos + 8, little);
                }

                // Enhanced Packet Block
                else if (blockType == 6 && len >= 32) {

                    int interfaceId =
                        (int) readNumber(data, pos + 8, little);

                    long packetLength =
                        readNumber(data, pos + 20, little);

                    int packetStart = pos + 28;

                    if (interfaceId == 0 && linkType == 1 &&
                        packetLength <= len - 32 &&
                        packetLength <= data.length - packetStart) {

                        int n = (int) packetLength;

                        byte[] packet = Arrays.copyOfRange(
                            data, packetStart, packetStart + n);

                        packetNo++;
                        ethernet++;

                        // Count IPv4, TCP and UDP packets
                        if (n >= 34 &&
                            readShort(packet, 12, false) == 0x0800) {

                            int ipLength = (packet[14] & 15) * 4;

                            if (ipLength >= 20 && n >= 14 + ipLength) {

                                ipv4++;

                                int protocol = packet[23] & 255;

                                if (protocol == 6)
                                    tcp++;

                                if (protocol == 17)
                                    udp++;
                            }
                        }

                        // Display first 10 packets
                        if (packetNo <= 10)
                            analyze(packet, n, packetNo);
                    }
                }

                pos += len;
            }

            // Display summary
            System.out.println("\n--- PROTOCOL SUMMARY ---");
            System.out.println("Ethernet packets: " + ethernet);
            System.out.println("IPv4 packets: " + ipv4);
            System.out.println("TCP packets: " + tcp);
            System.out.println("UDP packets: " + udp);

            System.out.println("Packets displayed in detail: " +
                Math.min(packetNo, 10));

        } catch (Exception e) {

            System.out.println("Error: " + e.getMessage());

        } finally {
            sc.close();
        }
    }
}
