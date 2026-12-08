import java.util.Scanner;

public class WiresharkAnalyzer_14 {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        StringBuilder cleanHexString = new StringBuilder();

        System.out.println("Paste the Wireshark Hex Dump below.");
        System.out.println(
            "Type 'END' on a new line when finished:"
        );

        while (true) {
            String line = scanner.nextLine().trim();

            if (line.equalsIgnoreCase("END")) {
                break;
            }

            String[] words = line.split("\\s+");

            for (String word : words) {
                if (word.matches("(?i)[0-9a-f]{2}")) {
                    cleanHexString.append(word);
                }
            }
        }

        int length = cleanHexString.length() / 2;
        int[] packet = new int[length];

        for (int i = 0; i < packet.length; i++) {
            packet[i] = Integer.parseInt(
                cleanHexString.substring(i * 2, i * 2 + 2),
                16
            );
        }

        if (packet.length < 34) {
            System.out.println(
                "Packet is too short for Ethernet and IPv4 headers."
            );
            scanner.close();
            return;
        }

        System.out.println("\n--- PACKET ANALYSIS ---");

        System.out.println("\n1. ETHERNET LAYER:");

        System.out.printf(
            "Destination MAC : %02X:%02X:%02X:%02X:%02X:%02X%n",
            packet[0], packet[1], packet[2],
            packet[3], packet[4], packet[5]
        );

        System.out.printf(
            "Source MAC      : %02X:%02X:%02X:%02X:%02X:%02X%n",
            packet[6], packet[7], packet[8],
            packet[9], packet[10], packet[11]
        );

        int etherType = (packet[12] << 8) | packet[13];

        System.out.printf("EtherType       : 0x%04X%n", etherType);

        if (etherType != 0x0800) {
            System.out.println(
                "This program analyzes IPv4 packets only."
            );
            scanner.close();
            return;
        }

        int version = packet[14] >> 4;
        int ipHeaderLength = (packet[14] & 0x0F) * 4;

        if (version != 4 ||
            ipHeaderLength < 20 ||
            packet.length < 14 + ipHeaderLength) {
            System.out.println("Invalid or incomplete IPv4 packet.");
            scanner.close();
            return;
        }

        System.out.println("\n2. IP LAYER:");

        System.out.printf(
            "Source IP       : %d.%d.%d.%d%n",
            packet[26], packet[27], packet[28], packet[29]
        );

        System.out.printf(
            "Destination IP  : %d.%d.%d.%d%n",
            packet[30], packet[31], packet[32], packet[33]
        );

        int protocol = packet[23];

        System.out.println(
            "Protocol Number : " + protocol +
            (protocol == 6 ? " (TCP)" :
             protocol == 17 ? " (UDP)" : " (Other)")
        );

        int transportOffset = 14 + ipHeaderLength;

        if (protocol == 6 || protocol == 17) {
            if (packet.length < transportOffset + 4) {
                System.out.println("Transport header is incomplete.");
                scanner.close();
                return;
            }

            int srcPort =
                (packet[transportOffset] << 8) |
                packet[transportOffset + 1];

            int destPort =
                (packet[transportOffset + 2] << 8) |
                packet[transportOffset + 3];

            if (protocol == 6) {
                System.out.println("\n3. TCP LAYER:");
                System.out.println("Source Port      : " + srcPort);
                System.out.println("Destination Port : " + destPort);
            } else {
                System.out.println("\n3. UDP LAYER:");
                System.out.println("Source Port      : " + srcPort);
                System.out.println("Destination Port : " + destPort);
            }
        } else {
            System.out.println(
                "Packet does not contain TCP or UDP."
            );
        }

        scanner.close();
    }
}
