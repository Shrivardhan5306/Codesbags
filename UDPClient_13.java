import java.io.*;
import java.net.*;

public class UDPClient_13 {
    static final int PORT=5005;
    static final int CHUNK_SIZE=900;
    static final int MAX_RETRIES=5;
    static final String SERVER_IP="127.0.0.1";

    static DatagramSocket client;
    static InetAddress address;

    public static void sendPacket(byte[] data,int expectedSeq) throws IOException {
        DatagramPacket packet=new DatagramPacket(data,data.length,address,PORT);

        for(int retry=1;retry<=MAX_RETRIES;retry++) {
            client.send(packet);

            try {
                while(true) {
                    byte[] buffer=new byte[100];
                    DatagramPacket ackPacket=new DatagramPacket(buffer,buffer.length);
                    client.receive(ackPacket);

                    if(!ackPacket.getAddress().equals(address) || ackPacket.getPort()!=PORT) continue;

                    DataInputStream in=new DataInputStream(new ByteArrayInputStream(ackPacket.getData(),ackPacket.getOffset(),ackPacket.getLength()));

                    if(in.readUnsignedByte()==3 && in.readInt()==expectedSeq) return;
                }
            }
            catch(SocketTimeoutException e) {
                System.out.println("Timeout. Retry: "+retry);
            }
        }

        throw new IOException("Server not responding. Transfer stopped.");
    }

    public static void sendFile(String fileName) throws IOException {
        File file=new File(fileName);

        if(!file.exists()) throw new FileNotFoundException(fileName);

        System.out.println("\nSending: "+fileName);

        ByteArrayOutputStream startBytes=new ByteArrayOutputStream();
        DataOutputStream startOut=new DataOutputStream(startBytes);
        startOut.writeByte(1);
        startOut.writeUTF(file.getName());
        startOut.writeLong(file.length());
        sendPacket(startBytes.toByteArray(),-1);

        try(FileInputStream fis=new FileInputStream(file)) {
            byte[] buffer=new byte[CHUNK_SIZE];
            int bytesRead;
            int seq=0;

            while((bytesRead=fis.read(buffer))!=-1) {
                ByteArrayOutputStream bytes=new ByteArrayOutputStream();
                DataOutputStream out=new DataOutputStream(bytes);
                out.writeByte(2);
                out.writeInt(seq);
                out.writeInt(bytesRead);
                out.write(buffer,0,bytesRead);

                sendPacket(bytes.toByteArray(),seq);
                System.out.println("Sent packet: "+seq);
                seq++;
            }
        }

        ByteArrayOutputStream endBytes=new ByteArrayOutputStream();
        DataOutputStream endOut=new DataOutputStream(endBytes);
        endOut.writeByte(4);
        sendPacket(endBytes.toByteArray(),-2);

        System.out.println("File sent successfully: "+fileName);
    }

    public static void main(String[] args) {
        String[] files={"script.py","test.txt","song.mp3","Video.mp4"};

        try {
            address=InetAddress.getByName(SERVER_IP);
            client=new DatagramSocket();
            client.setSoTimeout(2000);

            for(String file:files) sendFile(file);

            System.out.println("\nAll four files transferred successfully!");
        }
        catch(Exception e) {
            System.out.println("Client Error: "+e.getMessage());
        }
        finally {
            if(client!=null) client.close();
        }
    }
}
