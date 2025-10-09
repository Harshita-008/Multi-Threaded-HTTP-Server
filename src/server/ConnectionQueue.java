package src.server;

import java.net.Socket;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

public class ConnectionQueue {
    private final BlockingQueue<Socket> queue = new LinkedBlockingQueue<>();

    public void enqueue(Socket socket) {
        queue.add(socket);
    }

    public Socket dequeue() throws InterruptedException {
        return queue.take();
    }
}