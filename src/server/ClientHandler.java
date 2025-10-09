package src.server;

import src.config.ServerConfig;
import src.handlers.*;
import src.http.*;
import src.utils.Logger;

import java.io.*;
import java.net.Socket;
import java.net.SocketTimeoutException;

public class ClientHandler implements Runnable {
    private final Socket socket;
    private final ServerConfig config;
    private static final int KEEP_ALIVE_TIMEOUT_MS = 30_000; // 30 seconds
    private static final int MAX_PERSISTENT_REQUESTS = 100;

    public ClientHandler(Socket socket, ServerConfig config) {
        this.socket = socket;
        this.config = config;
    }

    @Override
    public void run() {
        String threadName = "[Thread-" + Thread.currentThread() + "]";
        
        try {
            socket.setSoTimeout(KEEP_ALIVE_TIMEOUT_MS);
            InputStream in = socket.getInputStream();
            OutputStream out = socket.getOutputStream();
            BufferedReader reader = new BufferedReader(new InputStreamReader(in));
            
            boolean keepAlive = true;
            int requestCount = 0;

            while (keepAlive && requestCount < MAX_PERSISTENT_REQUESTS && !socket.isClosed()) {
                try {
                    HttpRequest request = RequestParser.parse(reader);
                    requestCount++;
                    
                    Logger.info(threadName + " Request: " + request.getMethod() + " " + request.getPath() + " HTTP/" + request.getVersion());

                    // Host header validation (mandatory)
                    String hostHeader = request.getHeaders().get("Host");
                    if (hostHeader == null) {
                        Logger.error(threadName + " Missing Host header - returning 400");
                        HttpResponse response = ErrorHandler.badRequest();
                        response.addHeader("Connection", "close");
                        out.write(response.toBytes());
                        out.flush();
                        break;
                    }

                    // Validate Host matches server address
                    String expectedHost1 = config.getHost() + ":" + config.getPort();
                    String expectedHost2 = "localhost:" + config.getPort();
                    String expectedHost3 = "127.0.0.1:" + config.getPort();
                    
                    if (!hostHeader.equals(expectedHost1) && 
                        !hostHeader.equals(expectedHost2) && 
                        !hostHeader.equals(expectedHost3)) {
                        Logger.error(threadName + " Host mismatch: " + hostHeader + " - returning 403");
                        HttpResponse response = ErrorHandler.forbidden();
                        response.addHeader("Connection", "close");
                        out.write(response.toBytes());
                        out.flush();
                        break;
                    }
                    
                    Logger.info(threadName + " Host validation: " + hostHeader + " ✓");

                    // Handle request
                    HttpResponse response;
                    switch (request.getMethod()) {
                        case "GET":
                            response = GetHandler.handle(request, config, threadName);
                            break;
                        case "POST":
                            response = PostHandler.handle(request, config);
                            break;
                        default:
                            response = ErrorHandler.methodNotAllowed();
                    }

                    // Determine if connection should persist
                    String connectionHeader = request.getHeaders().getOrDefault("Connection", "").toLowerCase();
                    boolean clientWantsKeepAlive = connectionHeader.contains("keep-alive") || 
                                                   request.getVersion().equals("HTTP/1.1");
                    
                    if (clientWantsKeepAlive && requestCount < MAX_PERSISTENT_REQUESTS) {
                        response.addHeader("Connection", "keep-alive");
                        response.addHeader("Keep-Alive", "timeout=30, max=" + (MAX_PERSISTENT_REQUESTS - requestCount));
                        Logger.info(threadName + " Connection: keep-alive (request " + requestCount + "/" + MAX_PERSISTENT_REQUESTS + ")");
                    } else {
                        response.addHeader("Connection", "close");
                        keepAlive = false;
                        Logger.info(threadName + " Connection: close");
                    }

                    out.write(response.toBytes());
                    out.flush();

                } catch (SocketTimeoutException e) {
                    Logger.info(threadName + " Connection timeout - closing");
                    break;
                } catch (IOException e) {
                    if (!e.getMessage().contains("Connection reset") && 
                        !e.getMessage().contains("Broken pipe")) {
                        Logger.error(threadName + " Error reading request: " + e.getMessage());
                    }
                    break;
                }
            }

            if (requestCount >= MAX_PERSISTENT_REQUESTS) {
                Logger.info(threadName + " Max persistent requests reached - closing connection");
            }

        } catch (Exception e) {
            Logger.error(threadName + " Error handling client: " + e.getMessage());
        } finally {
            try { 
                socket.close(); 
                Logger.info(threadName + " Connection closed");
            } catch (IOException ignored) {}
        }
    }
}