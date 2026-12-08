import java.io.*;
import java.net.*;
import java.util.Scanner;

public class Client {

    private static final String HOST = "127.0.0.1";
    private static final int PORT = 5000;

    private static final Object ackLock = new Object();
    private static int acknowledgedSequence = 0;

    public static void main(String[] args) throws Exception {

        Scanner scanner = new Scanner(System.in);

        System.out.print("Enter client name: ");
        String name = scanner.nextLine();

        Socket socket = new Socket(HOST, PORT);

        BufferedReader in = new BufferedReader(
                new InputStreamReader(socket.getInputStream()));

        PrintWriter out = new PrintWriter(
                socket.getOutputStream(), true);

        out.println("HELLO|" + name);

        // Thread to receive messages and ACKs
        Thread receiver = new Thread(() -> {

            try {
                String line;

                while ((line = in.readLine()) != null) {

                    if (line.startsWith("ACK|")) {

                        int sequence = Integer.parseInt(
                                line.substring(4));

                        synchronized (ackLock) {

                            acknowledgedSequence = Math.max(
                                    acknowledgedSequence, sequence);

                            System.out.println(
                                    "\n[ACK RECEIVED] Message " +
                                    sequence + " acknowledged.");

                            ackLock.notifyAll();
                        }

                    } else if (line.startsWith("MSG|")) {

                        String[] parts = line.split("\\|", 3);

                        if (parts.length == 3) {
                            System.out.println(
                                    "\n[" + parts[1] + "]: " +
                                    parts[2]);
                        }

                    } else if (line.startsWith("WELCOME|")) {

                        System.out.println(
                                "Connected to server as " + name);
                    }
                }

            } catch (IOException e) {
                System.out.println("Connection closed.");
            }
        });

        receiver.setDaemon(true);
        receiver.start();

        int sequence = 0;

        System.out.println("Type a message. Type exit to quit.");

        while (true) {

            System.out.print("You: ");
            String message = scanner.nextLine();

            if (message.equalsIgnoreCase("exit")) {
                break;
            }

            sequence++;

            // Send one message
            out.println("MSG|" + sequence + "|" + message);

            System.out.println(
                    "[WAITING] Cannot send the next message until ACK.");

            // Wait for server acknowledgement
            synchronized (ackLock) {

                while (acknowledgedSequence < sequence) {
                    ackLock.wait();
                }
            }

            System.out.println(
                    "[READY] You can now send the next message.");
        }

        socket.close();
        scanner.close();
    }
}
