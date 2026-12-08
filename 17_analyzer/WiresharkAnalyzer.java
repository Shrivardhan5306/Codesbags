import java.util.Scanner;

public class WiresharkAnalyzer {
    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);
        String hex = "";

        System.out.println("Paste Wireshark Hex Stream:");
        System.out.println("Type END to finish:");

        while (true) {
            String line = sc.nextLine().trim();

            if (line.equalsIgnoreCase("END"))
                break;

            hex = hex + line.replaceAll("\\s+", "");
        }

        if (!hex.matches("(?i)[0-9a-f]+") || hex.length() % 2 != 0) {
            System.out.println("Invalid hexadecimal data!");
            sc.close();
            return;
        }

        int n = hex.length() / 2;
        int[] p = new int[n];

        for (int i = 0; i < n; i++) {
            p[i] = Integer.parseInt(
                hex.substring(i * 2, i * 2 + 2), 16
            );
        }

        if (n < 34) {
            System.out.println("Packet too short!");
            sc.close();
            return;
        }

        System.out.println("\n--- PACKET ANALYSIS ---");

        // Ethernet Header
        System.out.println("\n1. ETHERNET HEADER");

        System.out.printf("Destination MAC: %02X:%02X:%02X:%02X:%02X:%02X\n",
            p[0], p[1], p[2], p[3], p[4], p[5]);

        System.out.printf("Source MAC     : %02X:%02X:%02X:%02X:%02X:%02X\n",
            p[6], p[7], p[8], p[9], p[10], p[11]);

        int type = (p[12] << 8) | p[13];

        System.out.printf("EtherType      : 0x%04X", type);

        if (type == 0x0800)
            System.out.println(" (IPv4)");
        else if (type == 0x86DD)
            System.out.println(" (IPv6)");
        else if (type == 0x0806)
            System.out.println(" (ARP)");
        else {
            System.out.println("\nNot a supported IPv4 packet.");
            sc.close();
            return;
        }

        if (type != 0x0800) {
            System.out.println("This program analyzes IPv4 packets only.");
            sc.close();
            return;
        }

        // IPv4 Header
        int ip = 14;
        int version = p[ip] >> 4;
        int ihl = (p[ip] & 15) * 4;

        if (version != 4 || ihl < 20 || n < ip + ihl) {
            System.out.println("Invalid or incomplete IPv4 header!");
            sc.close();
            return;
        }

        int totalLength = (p[ip + 2] << 8) | p[ip + 3];
        int identification = (p[ip + 4] << 8) | p[ip + 5];
        int ttl = p[ip + 8];
        int protocol = p[ip + 9];

        System.out.println("\n2. IP HEADER");

        System.out.println("IP Version      : " + version);
        System.out.println("Header Length   : " + ihl + " bytes");
        System.out.println("Total Length    : " + totalLength + " bytes");
        System.out.println("Identification  : " + identification);
        System.out.println("TTL             : " + ttl);

        System.out.println("Source IP       : " +
            p[ip + 12] + "." + p[ip + 13] + "." +
            p[ip + 14] + "." + p[ip + 15]);

        System.out.println("Destination IP  : " +
            p[ip + 16] + "." + p[ip + 17] + "." +
            p[ip + 18] + "." + p[ip + 19]);

        System.out.println("Protocol Number : " + protocol);

        if (protocol == 6)
            System.out.println("Protocol        : TCP");
        else if (protocol == 17)
            System.out.println("Protocol        : UDP");
        else if (protocol == 1)
            System.out.println("Protocol        : ICMP");
        else
            System.out.println("Protocol        : Other");

        // Locate transport header
        int t = ip + ihl;

        // Check for fragmented IPv4 packets
        int fragment = (p[ip + 6] << 8) | p[ip + 7];

        if ((fragment & 0x1FFF) != 0) {
            System.out.println("Non-initial fragment: Transport header not analyzed.");
            sc.close();
            return;
        }

        // TCP Header
        if (protocol == 6) {

            if (n < t + 20) {
                System.out.println("Incomplete TCP header!");
                sc.close();
                return;
            }

            System.out.println("\n3. TCP HEADER");

            int src = (p[t] << 8) | p[t + 1];
            int dst = (p[t + 2] << 8) | p[t + 3];
            int tcpLength = ((p[t + 12] >> 4) & 15) * 4;
            int flags = p[t + 13];

            System.out.println("Source Port      : " + src);
            System.out.println("Destination Port : " + dst);
            System.out.println("Header Length    : " + tcpLength + " bytes");
            System.out.println("SYN              : " + ((flags & 2) != 0));
            System.out.println("ACK              : " + ((flags & 16) != 0));
            System.out.println("FIN              : " + ((flags & 1) != 0));
            System.out.println("RST              : " + ((flags & 4) != 0));
            System.out.println("PSH              : " + ((flags & 8) != 0));
            System.out.println("URG              : " + ((flags & 32) != 0));
        }

        // UDP Header
        else if (protocol == 17) {

            if (n < t + 8) {
                System.out.println("Incomplete UDP header!");
                sc.close();
                return;
            }

            System.out.println("\n3. UDP HEADER");

            int src = (p[t] << 8) | p[t + 1];
            int dst = (p[t + 2] << 8) | p[t + 3];
            int len = (p[t + 4] << 8) | p[t + 5];

            System.out.println("Source Port      : " + src);
            System.out.println("Destination Port : " + dst);
            System.out.println("UDP Length       : " + len + " bytes");
        }

        else if (protocol == 1) {
            System.out.println("\n3. ICMP HEADER");

            if (n >= t + 4) {
                int icmpType = p[t];
                int icmpCode = p[t + 1];
                int checksum = (p[t + 2] << 8) | p[t + 3];

                System.out.println("Type             : " + icmpType +
                    (icmpType == 8 ? " (Echo Request)" : icmpType == 0 ? " (Echo Reply)" : ""));
                System.out.println("Code             : " + icmpCode);
                System.out.printf("Checksum         : 0x%04X\n", checksum);

                if (n >= t + 8) {
                    int id = (p[t + 4] << 8) | p[t + 5];
                    int seq = (p[t + 6] << 8) | p[t + 7];
                    System.out.println("Identifier       : " + id);
                    System.out.println("Sequence Number  : " + seq);
                }
            } else {
                System.out.println("ICMP packet detected (header truncated).");
            }
        }

        sc.close();
    }
}

