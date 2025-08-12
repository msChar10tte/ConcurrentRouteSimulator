import java.util.*;

public class Main {
    public static final Map<Integer, Integer> sizeToFreq = new HashMap<>();
    private static final String LETTERS = "RLRFR";
    private static final int ROUTE_LENGTH = 100;
    private static final int THREADS_COUNT = 1000;

    public static void main(String[] args) throws InterruptedException {
        Thread loggerThread = new Thread(() -> {
            while (!Thread.currentThread().isInterrupted()) {
                try {
                    synchronized (sizeToFreq) {
                        sizeToFreq.wait();

                        Map.Entry<Integer, Integer> maxEntry = Collections.max(
                                sizeToFreq.entrySet(),
                                Map.Entry.comparingByValue()
                        );
                        System.out.println("Текущий лидер: " + maxEntry.getKey() +
                                " (встретилось " + maxEntry.getValue() + " раз)");
                    }
                } catch (InterruptedException e) {
                    System.out.println("Поток логгера был прерван.");
                    break;
                }
            }
        });
        loggerThread.start();

        List<Thread> workerThreads = new ArrayList<>();
        for (int i = 0; i < THREADS_COUNT; i++) {
            Thread worker = new Thread(() -> {
                String route = generateRoute(LETTERS, ROUTE_LENGTH);
                int rCount = (int) route.chars().filter(c -> c == 'R').count();

                synchronized (sizeToFreq) {
                    sizeToFreq.put(rCount, sizeToFreq.getOrDefault(rCount, 0) + 1);
                    sizeToFreq.notify();
                }
            });
            workerThreads.add(worker);
            worker.start();
        }

        for (Thread thread : workerThreads) {
            thread.join();
        }

        loggerThread.interrupt();
    }

    public static String generateRoute(String letters, int length) {
        Random random = new Random();
        StringBuilder route = new StringBuilder();
        for (int i = 0; i < length; i++) {
            route.append(letters.charAt(random.nextInt(letters.length())));
        }
        return route.toString();
    }
}