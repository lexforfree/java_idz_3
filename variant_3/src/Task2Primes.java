import java.util.concurrent.ConcurrentLinkedQueue;

/**
 * Задача 2. Параллельный поиск простых чисел в диапазоне [2; 1 000 000].
 * Диапазон делится на N частей по числу доступных процессоров.
 * Каждый поток добавляет найденные простые числа в ConcurrentLinkedQueue.
 */
public class Task2Primes {

    private static final int RANGE_START = 2;
    private static final int RANGE_END   = 1_000_000;

    public static void main(String[] args) throws InterruptedException {
        int processors = Runtime.getRuntime().availableProcessors();
        System.out.println("Параллельный поиск простых чисел");
        System.out.printf("Диапазон: [%d; %,d], потоков: %d%n%n",
                RANGE_START, RANGE_END, processors);

        ConcurrentLinkedQueue<Integer> primes = new ConcurrentLinkedQueue<>();
        Thread[] threads = new Thread[processors];

        int total = RANGE_END - RANGE_START + 1;
        int chunkSize = total / processors;

        long start = System.currentTimeMillis();

        for (int i = 0; i < processors; i++) {
            int from = RANGE_START + i * chunkSize;
            int to   = (i == processors - 1) ? RANGE_END : from + chunkSize - 1;

            threads[i] = new Thread(() -> {
                for (int n = from; n <= to; n++) {
                    if (isPrime(n)) {
                        primes.add(n);
                    }
                }
            });
            threads[i].start();
        }

        for (Thread t : threads) t.join();
        long elapsed = System.currentTimeMillis() - start;

        System.out.printf("Найдено простых чисел:\t%,d%n", primes.size());
        System.out.printf("Время выполнения:\t%,d мс%n", elapsed);
    }

    private static boolean isPrime(int n) {
        if (n < 2) return false;
        if (n == 2) return true;
        if (n % 2 == 0) return false;
        for (int i = 3; (long) i * i <= n; i += 2) {
            if (n % i == 0) return false;
        }
        return true;
    }
}
