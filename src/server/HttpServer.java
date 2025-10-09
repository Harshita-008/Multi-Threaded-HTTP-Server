package src.server;

import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;

import src.config.ServerConfig;
import src.utils.Logger;

public class HttpServer {
    private final ServerConfig config;
    private final ThreadPool threadPool;

    public HttpServer(ServerConfig config) {
        this.config = config;
        this.threadPool = new ThreadPool(config.getMaxThreads());
    }

    public void start() {
        try (ServerSocket serverSocket = new ServerSocket(
                config.getPort(), 
                50, 
                InetAddress.getByName(config.getHost()))) {
            
            Logger.info("HTTP Server started on http://" + config.getHost() + ":" + config.getPort());
            Logger.info("Thread pool size: " + config.getMaxThreads());
            Logger.info("Serving files from 'resources' directory");
            Logger.info("Press Ctrl+C to stop the server");

            while (true) {
                Socket clientSocket = serverSocket.accept();
                Logger.info("Connection from " + clientSocket.getRemoteSocketAddress());
                threadPool.submit(new ClientHandler(clientSocket, config));
            }
        } catch (Exception e) {
            Logger.error("Server error: " + e.getMessage());
        }
    }
}