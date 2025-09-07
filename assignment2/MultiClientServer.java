import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.logging.Logger;

public class MultiClientServer {
    private static final Logger LOGGER = Logger.getLogger(MultiClientServer.class.getName());
    private static final int PORT = 12345;
    private static final int MAX_THREADS = 10; // Maximum number of concurrent clients
    private ServerSocket serverSocket;
    private final ExecutorService executorService;

    public MultiClientServer() {
        this.executorService = Executors.newFixedThreadPool(MAX_THREADS);
    }

    public void start() {
        try {
            serverSocket = new ServerSocket(PORT);
            LOGGER.info("Server started on port " + PORT);

            while (!serverSocket.isClosed()) {
                try {
                    Socket clientSocket = serverSocket.accept();
                    LOGGER.info("New client connected: " + clientSocket.getInetAddress().getHostAddress());
                    executorService.submit(() -> handleClient(clientSocket));
                } catch (IOException e) {
                    if (!serverSocket.isClosed()) {
                        LOGGER.severe("Error accepting client connection: " + e.getMessage());
                    }
                }
            }
        } catch (IOException e) {
            LOGGER.severe("Server failed to start: " + e.getMessage());
        } finally {
            shutdown();
        }
    }

    private void handleClient(Socket clientSocket) {
        try (
                BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
                PrintWriter out = new PrintWriter(clientSocket.getOutputStream(), true)
        ) {
            String inputLine;
            while ((inputLine = in.readLine()) != null) {
                if ("exit".equalsIgnoreCase(inputLine.trim())) {
                    out.println("Goodbye!");
                    break;
                }
                out.println("Server received: " + inputLine);
            }
        } catch (IOException e) {
            LOGGER.severe("Error handling client: " + e.getMessage());
        } finally {
            try {
                clientSocket.close();
                LOGGER.info("Client disconnected: " + clientSocket.getInetAddress().getHostAddress());
            } catch (IOException e) {
                LOGGER.severe("Error closing client socket: " + e.getMessage());
            }
        }
    }

    public void shutdown() {
        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
            executorService.shutdown();
            if (!executorService.isTerminated()) {
                executorService.shutdownNow();
            }
            LOGGER.info("Server shut down successfully");
        } catch (IOException e) {
            LOGGER.severe("Error during server shutdown: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        MultiClientServer server = new MultiClientServer();
        server.start();
    }
}