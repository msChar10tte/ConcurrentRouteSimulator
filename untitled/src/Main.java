import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class Main {
    public static final Map<Integer, Integer> sizeToFreq = new HashMap<>();

    public static void main(String[] args) throws InterruptedException {
        List<Thread> threads = new ArrayList<>();
        int routeCount = 1000;

        for (int i = 0; i < routeCount; i++) {
            Thread thread = new Thread(() -> {
                String route = generateRoute("RLRFR", 100);

                int rCount = 0;
                for (char c : route.toCharArray()) {
                    if (c == 'R') {
                        rCount++;
                    }
                }

                synchronized (sizeToFreq) {
                    sizeToFreq.put(rCount, sizeToFreq.getOrDefault(rCount, 0) + 1);
                }
            });
            threads.add(thread);
            thread.start();
        }

        for (Thread thread : threads) {
            thread.join();
        }

        printStatistics();
    }

    public static String generateRoute(String letters, int length) {
        Random random = new Random();
        StringBuilder route = new StringBuilder();
        for (int i = 0; i < length; i++) {
            route.append(letters.charAt(random.nextInt(letters.length())));
        }
        return route.toString();
    }

    private static void printStatistics() {
        if (sizeToFreq.isEmpty()) {
            System.out.println("Статистика не была собрана.");
            return;
        }

        Map.Entry<Integer, Integer> maxEntry = Collections.max(sizeToFreq.entrySet(), Map.Entry.comparingByValue());

        System.out.println("Самое частое количество повторений " + maxEntry.getKey() +
                " (встретилось " + maxEntry.getValue() + " раз)");

        System.out.println("Другие размеры:");
        sizeToFreq.entrySet().stream()
                .filter(entry -> !entry.equals(maxEntry))
                .sorted(Map.Entry.<Integer, Integer>comparingByValue().reversed())
                .forEach(entry ->
                        System.out.println("- " + entry.getKey() + " (" + entry.getValue() + " раз)")
                );
    }
}