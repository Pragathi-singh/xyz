
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Scanner;

public class DNSLookup {
    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        while (true) {

            System.out.println("\n1. URL to IP");
            System.out.println("2. IP to Hostname");
            System.out.println("3. Exit");

            System.out.print("Enter choice: ");
            int choice = sc.nextInt();
            sc.nextLine();

            if (choice == 3) {
                System.out.println("Program terminated.");
                break;
            }

            try {

                if (choice == 1) {

                    System.out.print("Enter URL or hostname: ");
                    String host = sc.nextLine().trim();

                    host = host.replaceFirst("^https?://", "")
                               .split("[/:?#]")[0];

                    InetAddress[] addresses =
                        InetAddress.getAllByName(host);

                    for (InetAddress addr : addresses) {
                        System.out.println(
                            "IP Address: " + addr.getHostAddress()
                        );
                    }

                } else if (choice == 2) {

                    System.out.print("Enter IP Address: ");
                    String ip = sc.nextLine().trim();

                    InetAddress addr = InetAddress.getByName(ip);

                    System.out.println(
                        "Host Name: " + addr.getCanonicalHostName()
                    );

                } else {
                    System.out.println("Invalid choice.");
                }

            } catch (UnknownHostException e) {

                System.out.println(
                    "Error: Unable to resolve address."
                );
            }
        }

        sc.close();
    }
}
