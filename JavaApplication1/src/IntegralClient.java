import java.net.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicReference;
import java.io.IOException;

    public class IntegralClient {
    private static final String SERVER_HOST = "localhost";
    private static final int UDP_PORT = 5001;
    
    private static final int THREAD_COUNT = 7; 
    
    private final String clientId;
    private DatagramSocket udpSocket;
    private InetAddress serverAddress;
    private volatile boolean running = true;

    public IntegralClient() {
        this.clientId = "Client-" + System.currentTimeMillis();
        connect();
    }

    private void connect() {
        try {
            udpSocket = new DatagramSocket();
            serverAddress = InetAddress.getByName(SERVER_HOST);
            registerWithServer();
            startHeartbeat();
            listenForTasks();
            System.out.println(" The client is running with id: " + clientId);
        } catch (IOException ex) {
            System.err.println(" Failed to connect: " + ex.getMessage());
        }
    }

    private void registerWithServer() throws IOException {
        sendUDP("REGISTER|" + clientId);
    }

    private void startHeartbeat() {
        new Thread(() -> {
            while (running) {
                try {
                    sendUDP("HEARTBEAT|" + clientId);
                    Thread.sleep(5000);
                } catch (InterruptedException | IOException ex) {
                    break;
                }
            }
        }).start();
    }

    private void listenForTasks() {
        new Thread(() -> {
            try {
                byte[] buffer = new byte[4096];
                while (running) {
                    DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                    udpSocket.setSoTimeout(1000);
                    try {
                        udpSocket.receive(packet);
                    } catch (SocketTimeoutException ex) {
                        continue;
                    }
                    String msg = new String(packet.getData(), 0, packet.getLength()).trim();
                    handleTask(msg);
                }
            } catch (IOException ex) {
                if (running) System.err.println("Failed to receive: " + ex.getMessage());
            }
        }).start();
    }

    private void handleTask(String message) {
        String[] parts = message.split("\\|");
        if (!"TASK".equals(parts[0]) || parts.length < 6) return;
        try {
            int taskId = Integer.parseInt(parts[1]);
            // Используем replace(',', '.') для безопасности
            double start = Double.parseDouble(parts[2].replace(',', '.'));
            double end = Double.parseDouble(parts[3].replace(',', '.'));
            double step = Double.parseDouble(parts[4].replace(',', '.'));
            int totalClients = Integer.parseInt(parts[5]);
            
            double result = calculateIntegral(start, end, step);
            
            // Форматируем результат с точкой (Locale.US)
            sendUDP(String.format(java.util.Locale.US, "RESULT|%d|%.10f|%d", 
                    taskId, result, totalClients));
            System.out.println(" Task with id " + taskId + " completed: " + result);

        } catch (Exception ex) {
            System.err.println(" Failed to calculate: " + ex.getMessage());
            // Отправляем ошибку серверу
            try {
                int taskId = Integer.parseInt(parts[1]);
                sendUDP("ERROR|" + taskId + "|" + ex.getMessage());
            } catch (IOException e) {
                System.err.println(" Failed to sent error: " + e.getMessage());
            }
        }
    }

    private double calculateIntegral(double start, double end, double step) throws Exception {
        double chunk = (end - start) / THREAD_COUNT;
        AtomicReference<Double> total = new AtomicReference<>(0.0);
        AtomicReference<Exception> error = new AtomicReference<>(null);
        List<Thread> threads = new ArrayList<>();

        for (int i = 0; i < THREAD_COUNT; i++) {
            double s = start + i * chunk;
            double e = (i == THREAD_COUNT - 1) ? end : start + (i + 1) * chunk;
            Thread t = new Thread(new IntegralSubTask(s, e, step, total, error));
            threads.add(t);
            t.start();
        }

        for (Thread t : threads) {
            try { t.join(); } catch (InterruptedException ex) { Thread.currentThread().interrupt(); }
        }
        

        if (error.get() != null) throw error.get();
        return total.get();
    }

    private void sendUDP(String msg) throws IOException {
        byte[] data = msg.getBytes();
        udpSocket.send(new DatagramPacket(data, data.length, serverAddress, UDP_PORT));
    }

    public void stop() {
        running = false;
        if (udpSocket != null && !udpSocket.isClosed()) {
            udpSocket.close();
        }
    }

    public static void main(String[] args) {
        IntegralClient client = new IntegralClient();
        Runtime.getRuntime().addShutdownHook(new Thread(client::stop));
    }
}