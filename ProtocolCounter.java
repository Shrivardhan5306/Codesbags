import java.io.*;
import java.util.*;

public class ProtocolCounter {

    public static void main(String[] args){

        String inputFile = "packets.csv";
        String outputFile = "protocol_counts.csv";

        Map<String, Integer> counts = new LinkedHashMap<>();

        try (BufferedReader br = new BufferedReader(
                new FileReader(inputFile))) {

            String line;
            String[] headers = br.readLine().split(",");
            int protocolIndex = -1;

            // Find the Protocol column
            for (int i = 0; i < headers.length; i++) {
                if (headers[i].trim()
                        .replace("\"", "")
                        .equalsIgnoreCase("Protocol")) {
                    protocolIndex = i;
                    break;
                }
            }

            if (protocolIndex == -1) {
                System.out.println(
                    "Protocol column not found in CSV!");
                return;
            }

            // Count each protocol
            while ((line = br.readLine()) != null) {
                String[] columns = line.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)", -1);

                if (protocolIndex < columns.length) {
                    String protocol = columns[protocolIndex]
                            .trim().replace("\"", "")
                            .toUpperCase();

                    if (!protocol.isEmpty()) {
                        counts.put(protocol,
                            counts.getOrDefault(protocol, 0) + 1);
                    }
                }
            }

            // Display counts
            System.out.println("Protocol Packet Counts");
            System.out.println("-----------------------");

            int total = 0;

            for (Map.Entry<String, Integer> entry
                    : counts.entrySet()) {
                System.out.println(entry.getKey()
                        + " : " + entry.getValue());
                total += entry.getValue();
            }

            System.out.println("-----------------------");
            System.out.println("TOTAL : " + total);

            // Write results to CSV
            try (PrintWriter pw = new PrintWriter(
                    new FileWriter(outputFile))) {

                pw.println("Protocol,Packet_Count");

                for (Map.Entry<String, Integer> entry
                        : counts.entrySet()) {
                    pw.println(entry.getKey()
                            + "," + entry.getValue());
                }

                pw.println("TOTAL," + total);
            }

            System.out.println(
                "Results saved to " + outputFile);

        } catch (IOException e) {
            System.out.println(
                "Error: " + e.getMessage());
            System.out.println(
                "Make sure packets.csv exists in this folder.");
        }
    }
}
