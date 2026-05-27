package task1lw5.server;

import task1lw5.models.ActiveUsers;
import task1lw5.models.User;

import java.io.*;
import java.net.*;

public class UPDServer {
    private ActiveUsers userList;
    private DatagramSocket socket;
    private int port;
    private volatile boolean running = true;
    
    public UPDServer(int port) {
        this.port = port;
        this.userList = new ActiveUsers();
    }
    
    public void start() {
        try {
            socket = new DatagramSocket(port);
            System.out.println("========================================");
            System.out.println("UDP Registration Server started on port " + port);
            System.out.println("========================================");
            
            byte[] buffer = new byte[65536];
            
            while (running) {
                DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                socket.receive(packet);
                
                InetAddress clientAddress = packet.getAddress();
                int clientPort = packet.getPort();
                
                System.out.println("[Server] Request from: " + clientAddress.getHostAddress() + ":" + clientPort);
                
                // Реєстрація клієнта
                User user = new User(clientAddress, clientPort);
                if (!userList.contains(user)) {
                    userList.add(user);
                    System.out.println("[Server] New client registered. Total: " + userList.size());
                }
                
                // Відправка списку всіх зареєстрованих клієнтів
                sendUserList(packet.getAddress(), packet.getPort());
            }
        } catch (SocketException e) {
            System.out.println("[Server] Stopped");
        } catch (IOException e) {
            System.err.println("[Server] Error: " + e.getMessage());
        } finally {
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
        }
    }
    
    private void sendUserList(InetAddress address, int port) throws IOException {
        for (User user : userList.getUsers()) {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ObjectOutputStream oos = new ObjectOutputStream(baos);
            oos.writeObject(user);
            oos.flush();
            
            byte[] data = baos.toByteArray();
            DatagramPacket packet = new DatagramPacket(data, data.length, address, port);
            socket.send(packet);
        }
        
        // Відправка сигналу завершення (пакет нульової довжини)
        byte[] endSignal = new byte[0];
        DatagramPacket endPacket = new DatagramPacket(endSignal, 0, address, port);
        socket.send(endPacket);
        
        System.out.println("[Server] Sent " + userList.size() + " users to " + address.getHostAddress());
    }
    
    public void stop() {
        running = false;
        if (socket != null) {
            socket.close();
        }
    }
    
    public static void main(String[] args) {
        UPDServer server = new UPDServer(1501);
        server.start();
    }
}
