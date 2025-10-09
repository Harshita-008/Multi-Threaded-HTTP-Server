package src.server;

import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

import src.utils.Logger;

public class ThreadPool {
    private final ThreadPoolExecutor executor;
    private final BlockingQueue<Runnable> overflowQueue;
    private final AtomicInteger queuedTasks;
    private final int maxThreads;

    public ThreadPool(int maxThreads) {
        this.maxThreads = maxThreads;
        this.overflowQueue = new LinkedBlockingQueue<>();
        this.queuedTasks = new AtomicInteger(0);
        
        // Create bounded queue to allow rejection when saturated
        BlockingQueue<Runnable> workQueue = new ArrayBlockingQueue<>(maxThreads);
        
        this.executor = new ThreadPoolExecutor(
                maxThreads, 
                maxThreads,
                0L, 
                TimeUnit.MILLISECONDS,
                workQueue,
                new ThreadPoolExecutor.AbortPolicy()
        );

        // Start queue drainer thread
        startQueueDrainer();
        
        // Start monitoring thread
        startMonitoring();
    }

    public void submit(Runnable task) {
        try {
            executor.execute(task);
        } catch (RejectedExecutionException e) {
            // Thread pool saturated - queue the task
            Logger.info("Warning: Thread pool saturated, queuing connection");
            queuedTasks.incrementAndGet();
            overflowQueue.offer(task);
        }
    }

    private void startQueueDrainer() {
        Thread drainer = new Thread(() -> {
            while (!Thread.currentThread().isInterrupted()) {
                try {
                    Runnable task = overflowQueue.take();
                    boolean submitted = false;
                    
                    while (!submitted && !Thread.currentThread().isInterrupted()) {
                        try {
                            executor.execute(task);
                            submitted = true;
                            queuedTasks.decrementAndGet();
                            Logger.info("Connection dequeued, assigned to thread");
                        } catch (RejectedExecutionException ex) {
                            // Still full, wait and retry
                            Thread.sleep(100);
                        }
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        });
        drainer.setDaemon(true);
        drainer.setName("QueueDrainer");
        drainer.start();
    }

    private void startMonitoring() {
        Thread monitor = new Thread(() -> {
            while (!Thread.currentThread().isInterrupted()) {
                try {
                    Thread.sleep(5000); // Log every 5 seconds
                    int active = executor.getActiveCount();
                    int queued = queuedTasks.get();
                    
                    if (active > 0 || queued > 0) {
                        Logger.info("Thread pool status: " + active + "/" + maxThreads + " active, " + 
                                    queued + " queued");
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        });
        monitor.setDaemon(true);
        monitor.setName("PoolMonitor");
        monitor.start();
    }

    public void shutdown() {
        executor.shutdown();
    }
}