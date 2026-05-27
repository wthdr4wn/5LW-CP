package task1lw5.client;

import task1lw5.models.ActiveUsers;
import task1lw5.models.User;

import java.io.*;
import java.net.*;

public class UDPClient {
    private String serverAddress;
    private int serverPort;
    private int timeout = 5000;
    
    public UDPClient(String serverAddress, int serverPort) {
        this.serverAddress = serverAddress;
        this.serverPort = serverPort;
    }
    
    public ActiveUsers getRegisteredUsers() {
        ActiveUsers userList = new ActiveUsers();
        
        try (DatagramSocket socket = new DatagramSocket()) {
            socket.setSoTimeout(timeout);
            
            InetAddress address = InetAddress.getByName(serverAddress);
            
            // Відправка порожнього запиту для реєстрації
            byte[] requestData = "REGISTER".getBytes();
            DatagramPacket requestPacket = new DatagramPacket(requestData, requestData.length, address, serverPort);
            socket.send(requestPacket);
            System.out.println("[Client] Registration request sent to " + serverAddress + ":" + serverPort);
            
            // Отримання відповідей від сервера
            byte[] buffer = new byte[65536];
            int receivedCount = 0;
            
            while (true) {
                DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                socket.receive(packet);
                
                if (packet.getLength() == 0) {
                    break; // Кінець списку
                }
                
                ByteArrayInputStream bais = new ByteArrayInputStream(packet.getData(), 0, packet.getLength());
                ObjectInputStream ois = new ObjectInputStream(bais);
                User user = (User) ois.readObject();
                userList.add(user);
                receivedCount++;
            }
            
            System.out.println("[Client] Received " + receivedCount + " registered users");
            
        } catch (SocketTimeoutException e) {
            System.out.println("[Client] Receive timeout - no response from server");
        } catch (Exception e) {
            System.err.println("[Client] Error: " + e.getMessage());
        }
        
        return userList;
    }
    
    public static void main(String[] args) {
        UDPClient client = new UDPClient("localhost", 1501);
        ActiveUsers users = client.getRegisteredUsers();
        
        System.out.println("\n========================================");
        System.out.println("Registered users (" + users.size() + "):");
        System.out.println(users);
        System.out.println("========================================");
    }
}
