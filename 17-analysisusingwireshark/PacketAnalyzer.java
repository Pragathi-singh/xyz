
import java.util.ArrayList;
import java.util.Scanner;

public class PacketAnalyzer {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);
        ArrayList<Integer> bytes = new ArrayList<>();

        System.out.println("Paste Wireshark Hex Dump:");
        System.out.println("Enter END when finished:");

        while (true) {

            String line = sc.nextLine().trim();

            if (line.equalsIgnoreCase("END"))
                break;

            String[] parts = line.split("\\s+");

            for (String part : parts) {

                if (part.matches("[0-9A-Fa-f]{2}")) {
                    bytes.add(Integer.parseInt(part, 16));
                }
            }
        }

        int[] data = new int[bytes.size()];

        for (int i = 0; i < data.length; i++) {
            data[i] = bytes.get(i);
        }

        if (data.length < 24) {
            System.out.println("Invalid or incomplete packet.");
            sc.close();
            return;
        }

        System.out.println("\n--- PACKET ANALYSIS ---");

        int ipStart = 4;

        System.out.println("\n1. PACKET TYPE:");
        System.out.println("Windows Loopback Capture");

        if ((data[ipStart] >> 4) != 4) {
            System.out.println("IPv4 packet not found.");
            sc.close();
            return;
        }

        int ipHeaderLength = (data[ipStart] & 15) * 4;

        if (data.length < ipStart + ipHeaderLength) {
            System.out.println("Incomplete IP header.");
            sc.close();
            return;
        }

        System.out.println("\n2. IP LAYER:");

        System.out.printf("Source IP       : %d.%d.%d.%d\n",
                data[ipStart + 12], data[ipStart + 13],
                data[ipStart + 14], data[ipStart + 15]);

        System.out.printf("Destination IP  : %d.%d.%d.%d\n",
                data[ipStart + 16], data[ipStart + 17],
                data[ipStart + 18], data[ipStart + 19]);

        int protocol = data[ipStart + 9];

        String protocolName;

        if (protocol == 6)
            protocolName = "TCP";
        else if (protocol == 17)
            protocolName = "UDP";
        else
            protocolName = "Other";

        System.out.println("Protocol Number : " +
                protocol + " (" + protocolName + ")");

        int transportStart = ipStart + ipHeaderLength;

        if (protocol == 6) {

            System.out.println("\n3. TCP LAYER:");

            if (data.length < transportStart + 20) {
                System.out.println("Incomplete TCP header.");
            }
            else {

                int sourcePort =
                        (data[transportStart] << 8)
                        | data[transportStart + 1];

                int destinationPort =
                        (data[transportStart + 2] << 8)
                        | data[transportStart + 3];

                System.out.println("Source Port      : " + sourcePort);
                System.out.println("Destination Port : " + destinationPort);
            }
        }

        else if (protocol == 17) {

            System.out.println("\n3. UDP LAYER:");

            if (data.length < transportStart + 8) {
                System.out.println("Incomplete UDP header.");
            }
            else {

                int sourcePort =
                        (data[transportStart] << 8)
                        | data[transportStart + 1];

                int destinationPort =
                        (data[transportStart + 2] << 8)
                        | data[transportStart + 3];

                System.out.println("Source Port      : " + sourcePort);
                System.out.println("Destination Port : " + destinationPort);
            }
        }

        sc.close();
    }
}
