
import java.io.*;
import java.net.*;

public class UDPServer_13 {
    public static void main(String[] args) {
        final int PORT=5005;
        final int BUFFER_SIZE=1200;

        try {
            DatagramSocket server=new DatagramSocket(PORT);
            File folder=new File("ReceivedFiles");
            folder.mkdirs();
            System.out.println("UDP Server Started...");
            System.out.println("Waiting for client...");

            while(true) {
                byte[] buffer=new byte[BUFFER_SIZE];
                DatagramPacket packet=new DatagramPacket(buffer,buffer.length);
                server.receive(packet);

                DataInputStream in=new DataInputStream(new ByteArrayInputStream(packet.getData(),packet.getOffset(),packet.getLength()));
                int type=in.readUnsignedByte();

                if(type!=1) continue;

                String fileName=in.readUTF();
                long fileSize=in.readLong();
                File output=new File(folder,new File(fileName).getName());

                System.out.println("\nReceiving: "+fileName);
                System.out.println("File size: "+fileSize+" bytes");

                long received=0;
                int expectedSeq=0;

                try(FileOutputStream fos=new FileOutputStream(output)) {
                    sendAck(server,packet.getAddress(),packet.getPort(),-1);

                    while(true) {
                        byte[] dataBuffer=new byte[BUFFER_SIZE];
                        DatagramPacket dataPacket=new DatagramPacket(dataBuffer,dataBuffer.length);
                        server.receive(dataPacket);

                        if(!dataPacket.getAddress().equals(packet.getAddress()) || dataPacket.getPort()!=packet.getPort()) continue;

                        DataInputStream din=new DataInputStream(new ByteArrayInputStream(dataPacket.getData(),dataPacket.getOffset(),dataPacket.getLength()));
                        int packetType=din.readUnsignedByte();

                        if(packetType==2) {
                            int seq=din.readInt();
                            int length=din.readInt();

                            if(length<0 || length>din.available()) continue;

                            byte[] fileData=new byte[length];
                            din.readFully(fileData);

                            if(seq==expectedSeq && received+length<=fileSize) {
                                fos.write(fileData);
                                received+=length;
                                expectedSeq++;
                                System.out.println("Received packet: "+seq);
                            }

                            if(seq<expectedSeq) sendAck(server,packet.getAddress(),packet.getPort(),seq);
                            else if(seq==expectedSeq-1) sendAck(server,packet.getAddress(),packet.getPort(),seq);
                        }
                        else if(packetType==1) {
                            sendAck(server,packet.getAddress(),packet.getPort(),-1);
                        }
                        else if(packetType==4) {
                            if(received==fileSize) {
                                sendAck(server,packet.getAddress(),packet.getPort(),-2);
                                System.out.println("File received successfully: "+fileName);
                                break;
                            }
                        }
                    }
                }
            }
        }
        catch(Exception e) {
            System.out.println("Server Error: "+e.getMessage());
        }
    }

    static void sendAck(DatagramSocket server,InetAddress address,int port,int seq) throws IOException {
        ByteArrayOutputStream bytes=new ByteArrayOutputStream();
        DataOutputStream out=new DataOutputStream(bytes);
        out.writeByte(3);
        out.writeInt(seq);
        byte[] ack=bytes.toByteArray();
        server.send(new DatagramPacket(ack,ack.length,address,port));
    }
}
