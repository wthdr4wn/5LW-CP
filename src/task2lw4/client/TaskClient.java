package task2lw4.client;

import task2lw4.common.Executable;
import task2lw4.common.Result;

import java.io.*;
import java.net.Socket;

public class TaskClient {
    private String host;
    private int port;

    public TaskClient(String host, int port) {
        this.host = host;
        this.port = port;
    }

    public Result executeTask(Executable task, int param) {
        try (Socket socket = new Socket(host, port);
             ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
             ObjectInputStream in = new ObjectInputStream(socket.getInputStream())) {

            // 1. Відправляємо назву класу завдання та його байт-код
            String taskClassName = task.getClass().getName();
            String classFilePath = "bin/client/" + task.getClass().getSimpleName() + ".class";

            // Отримуємо байт-код класу завдання
            byte[] taskClassBytes = getClassBytes(task.getClass());

            out.writeObject(taskClassName);
            out.writeObject(taskClassBytes);

            // 2. Відправляємо параметри завдання
            out.writeObject(param);
            out.flush();

            // 3. Отримуємо результат
            Result result = (Result) in.readObject();
            return result;

        } catch (Exception e) {
            System.err.println("Client error: " + e.getMessage());
            return null;
        }
    }

    private byte[] getClassBytes(Class<?> clazz) throws IOException {
        String classFilePath = "client/" + clazz.getSimpleName() + ".class";
        try (InputStream is = clazz.getResourceAsStream("/" + classFilePath);
             ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            if (is == null) {
                throw new IOException("Class file not found: " + classFilePath);
            }
            byte[] buffer = new byte[4096];
            int bytesRead;
            while ((bytesRead = is.read(buffer)) != -1) {
                baos.write(buffer, 0, bytesRead);
            }
            return baos.toByteArray();
        }
    }

    public static void main(String[] args) {
        TaskClient client = new TaskClient("localhost", 12345);
        JobFactorial job = new JobFactorial();
        Result result = client.executeTask(job, 50);
        if (result != null) {
            System.out.println("Result: " + result.getOutput());
            System.out.println("Time: " + result.getCompletionTime() + " ms");
        }
    }
}
