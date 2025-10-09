package src;
import src.config.ServerConfig;
import src.server.HttpServer;

public class Main {
    public static void main(String[] args) {
        ServerConfig config = new ServerConfig(args);
        HttpServer server = new HttpServer(config);
        server.start();
    }
}