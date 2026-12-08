import java.io.*;
import java.net.*;
import java.util.Scanner;

public class ChatServer {
    public static void main(String[] args) throws Exception {
        ServerSocket serverSocket = new ServerSocket(5000);

        System.out.println("Server waiting on port 5000...");

        Socket socket = serverSocket.accept();

        System.out.println("Client connected! Start chatting.");

        Thread receiveThread = new Thread(new Runnable() {
            public void run() {
                try {
                    BufferedReader in = new BufferedReader(
                        new InputStreamReader(socket.getInputStream())
                    );

                    String message;

                    while ((message = in.readLine()) != null) {
                        System.out.println("Client: " + message);
                    }
                } catch (Exception e) {
                    System.out.println("Client disconnected.");
                }
            }
        });

        receiveThread.start();

        PrintWriter out = new PrintWriter(
            socket.getOutputStream(), true
        );

        Scanner scanner = new Scanner(System.in);

        while (scanner.hasNextLine()) {
            String myMessage = scanner.nextLine();
            out.println(myMessage);

            if (myMessage.equalsIgnoreCase("exit")) {
                break;
            }
        }

        socket.close();
        serverSocket.close();
        scanner.close();
    }
}
