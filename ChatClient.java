import java.io.*;
import java.net.*;
import java.util.Scanner;

public class ChatClient {
    public static void main(String[] args) throws Exception {
        Socket socket = new Socket("localhost", 5000);

        System.out.println("Connected to Server! Start chatting.");

        Thread receiveThread = new Thread(new Runnable() {
            public void run() {
                try {
                    BufferedReader in = new BufferedReader(
                        new InputStreamReader(socket.getInputStream())
                    );

                    String message;

                    while ((message = in.readLine()) != null) {
                        System.out.println("Server: " + message);
                    }
                } catch (Exception e) {
                    System.out.println("Server disconnected.");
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
        scanner.close();
    }
}
