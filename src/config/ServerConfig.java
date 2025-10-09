package src.config;

public class ServerConfig {
    private int port = 8080;
    private String host = "127.0.0.1";
    private int maxThreads = 10;

    public ServerConfig(String[] args) {
        if (args.length >= 1) port = Integer.parseInt(args[0]);
        if (args.length >= 2) host = args[1];
        if (args.length >= 3) maxThreads = Integer.parseInt(args[2]);
    }

    public int getPort() { return port; }
    public String getHost() { return host; }
    public int getMaxThreads() { return maxThreads; }
}