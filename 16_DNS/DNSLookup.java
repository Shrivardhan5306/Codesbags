import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Scanner;

public class DNSLookup {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.print("Enter IP address or Hostname (URL): ");
        String input = scanner.nextLine().trim();

        try {
            // InetAddress automatically handles both IP to Hostname and Hostname to IP
            InetAddress address = InetAddress.getByName(input);
            
            // Check if the input is an IP address
            if (input.equals(address.getHostAddress())) {
                System.out.println("Resolved Hostname: " + address.getHostName());
            } else {
                // Input was a hostname
                System.out.println("Resolved IP Address: " + address.getHostAddress());
            }
        } catch (UnknownHostException e) {
            System.out.println("Error: Could not resolve '" + input + "'. Check your input or network connection.");
        }
        
        scanner.close();
    }
}
