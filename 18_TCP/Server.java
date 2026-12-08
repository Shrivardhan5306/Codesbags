import java.io.*;
import java.net.*;
import java.util.*;

public class Server {

    private static final int PORT = 5000;

    private static final List<ClientHandler> clients =
            Collections.synchronizedList(new ArrayList<>());

    public static void main(String[] args) throws IOException {

        ServerSocket serverSocket = new ServerSocket(PORT);

        System.out.println("TCP Chat Server started on port " + PORT);
        System.out.println("Waiting for clients...");

        while (true) {
            Socket socket = serverSocket.accept();

            ClientHandler handler = new ClientHandler(socket);

            // Separate thread for each client
            new Thread(handler).start();
        }
    }

    static void broadcast(String message, ClientHandler sender) {

        synchronized (clients) {
            for (ClientHandler client : clients) {
                if (client != sender) {
                    client.sendMessage(message);
                }
            }
        }
    }

    static class ClientHandler implements Runnable {

        private Socket socket;
        private BufferedReader in;
        private PrintWriter out;
        private String name;

        ClientHandler(Socket socket) {
            this.socket = socket;
        }

        public void run() {

            try {
                in = new BufferedReader(
                        new InputStreamReader(socket.getInputStream()));

                out = new PrintWriter(
                        socket.getOutputStream(), true);

                // Receive client name
                String hello = in.readLine();

                if (hello == null || !hello.startsWith("HELLO|")) {
                    return;
                }

                name = hello.substring(6);

                synchronized (clients) {
                    clients.add(this);
                }

                out.println("WELCOME|" + name);

                System.out.println(name + " connected.");

                String line;

                while ((line = in.readLine()) != null) {

                    String[] parts = line.split("\\|", 3);

                    if (parts.length < 3 || !parts[0].equals("MSG")) {
                        continue;
                    }

                    int sequence = Integer.parseInt(parts[1]);
                    String message = parts[2];

                    System.out.println(name + ": " + message);

                    // Broadcast to other clients
                    broadcast(
                            "MSG|" + name + "|" + message,
                            this);

                    // Wait 10 seconds before sending ACK
                    System.out.println(
                            "Waiting 10 seconds before ACK to " + name);

                    Thread.sleep(10000);

                    // Send application-level acknowledgement
                    out.println("ACK|" + sequence);

                    System.out.println(
                            "ACK sent to " + name +
                            " for message " + sequence);
                }

            } catch (IOException e) {

                System.out.println(name + " disconnected.");

            } catch (InterruptedException e) {

                Thread.currentThread().interrupt();

            } finally {

                synchronized (clients) {
                    clients.remove(this);
                }

                try {
                    socket.close();
                } catch (IOException ignored) {
                }
            }
        }

        void sendMessage(String message) {
            out.println(message);
        }
    }
}
