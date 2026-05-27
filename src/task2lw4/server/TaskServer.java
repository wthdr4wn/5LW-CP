package task2lw4.server;

import task2lw4.common.Executable;
import task2lw4.common.Result;
import task2lw4.serverlib.ResultImpl;

import java.io.*;
import java.net.*;
import java.lang.reflect.Field;

public class TaskServer {
    private int port;
    private volatile boolean running = true;
    private ServerSocket serverSocket;

    public TaskServer(int port) {
        this.port = port;
    }

    public void start() {
        try {
            serverSocket = new ServerSocket(port);
            System.out.println("========================================");
            System.out.println("Task Server started on port " + port);
            System.out.println("========================================");

            while (running) {
                System.out.println("\n[Server] Waiting for client...");
                Socket clientSocket = serverSocket.accept();
                System.out.println("[Server] Client connected: " + clientSocket.getInetAddress());

                new Thread(() -> handleClient(clientSocket)).start();
            }
        } catch (IOException e) {
            if (running) {
                System.err.println("[Server] Error: " + e.getMessage());
            }
        } finally {
            try {
                if (serverSocket != null) serverSocket.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
            System.out.println("[Server] Stopped");
        }
    }

    private void handleClient(Socket clientSocket) {
        try (
                ObjectInputStream in = new ObjectInputStream(clientSocket.getInputStream());
                ObjectOutputStream out = new ObjectOutputStream(clientSocket.getOutputStream())
        ) {
            String taskClassName = (String) in.readObject();
            byte[] taskClassBytes = (byte[]) in.readObject();

            System.out.println("[Server] Received task: " + taskClassName);

            String tempClassPath = "temp_" + taskClassName.replace('.', '_') + ".class";
            try (FileOutputStream fos = new FileOutputStream(tempClassPath)) {
                fos.write(taskClassBytes);
            }

            URLClassLoader classLoader = URLClassLoader.newInstance(
                    new URL[]{new File(".").toURI().toURL()}
            );
            Class<?> taskClass = classLoader.loadClass(taskClassName);

            int param = (Integer) in.readObject();

            Executable task = (Executable) taskClass.getDeclaredConstructor().newInstance();
            Field fieldN = taskClass.getDeclaredField("n");
            fieldN.setAccessible(true);
            fieldN.set(task, param);

            System.out.println("[Server] Executing factorial of " + param);

            long startTime = System.nanoTime();
            Object output = task.execute();
            long endTime = System.nanoTime();
            double completionTime = (endTime - startTime) / 1_000_000.0;

            System.out.println("[Server] Execution completed in " + completionTime + " ms");

            Result result = new ResultImpl(output, completionTime);
            out.writeObject(result);
            out.flush();

            new File(tempClassPath).delete();

        } catch (Exception e) {
            System.err.println("[Server] Error: " + e.getMessage());
        } finally {
            try {
                clientSocket.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public void stop() {
        running = false;
        try {
            if (serverSocket != null) serverSocket.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        TaskServer server = new TaskServer(12345);
        server.start();
    }
}