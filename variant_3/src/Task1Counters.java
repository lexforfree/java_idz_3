import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.LongAdder;

/**
 * Задача 1. Счётчики под нагрузкой.
 * Сравнение AtomicInteger и LongAdder при высокой конкуренции.
 */
public class Task1Counters {

    private static final int THREADS = 20;
    private static final int INCREMENTS_PER_THREAD = 500_000;
    private static final long EXPECTED = (long) THREADS * INCREMENTS_PER_THREAD;

    public static void main(String[] args) throws InterruptedException {
        System.out.println("Счётчики под нагрузкой");
        System.out.printf("Потоков: %d, инкрементов на поток: %,d, итого: %,d%n%n",
                THREADS, INCREMENTS_PER_THREAD, EXPECTED);

        long atomicTime = testAtomicInteger();
        long adderTime  = testLongAdder();

        System.out.println("Итог:");
        System.out.printf("AtomicInteger:\t\t%,d мс%n", atomicTime);
        System.out.printf("LongAdder:\t\t%,d мс%n", adderTime);
        System.out.printf("Ускорение LongAdder:\t%.2fx%n", (double) atomicTime / adderTime);

        System.out.println("""

Объяснение:
  AtomicInteger использует одну ячейку памяти + CAS-цикл.
  При высокой конкуренции потоки часто «промахиваются» и повторяют CAS,
  что приводит к bus-трафику и замедлению.

  LongAdder держит массив «ячеек» (Cell[]): каждый поток пишет
  преимущественно в свою ячейку, снижая конкуренцию.
  Итоговая сумма вычисляется только при вызове sum()/longValue().
  Поэтому LongAdder значительно быстрее при N потоков >> 1.
""");
    }

    private static long testAtomicInteger() throws InterruptedException {
        AtomicInteger counter = new AtomicInteger(0);
        Thread[] threads = new Thread[THREADS];

        for (int i = 0; i < THREADS; i++) {
            threads[i] = new Thread(() -> {
                for (int j = 0; j < INCREMENTS_PER_THREAD; j++) {
                    counter.incrementAndGet();
                }
            });
        }

        long start = System.currentTimeMillis();
        for (Thread t : threads) t.start();
        for (Thread t : threads) t.join();
        long elapsed = System.currentTimeMillis() - start;

        System.out.printf("AtomicInteger:\t\tрезультат = %,d (ожидалось %,d), время = %,d мс%n",
                counter.get(), EXPECTED, elapsed);
        return elapsed;
    }

    private static long testLongAdder() throws InterruptedException {
        LongAdder counter = new LongAdder();
        Thread[] threads = new Thread[THREADS];

        for (int i = 0; i < THREADS; i++) {
            threads[i] = new Thread(() -> {
                for (int j = 0; j < INCREMENTS_PER_THREAD; j++) {
                    counter.increment();
                }
            });
        }

        long start = System.currentTimeMillis();
        for (Thread t : threads) t.start();
        for (Thread t : threads) t.join();
        long elapsed = System.currentTimeMillis() - start;

        System.out.printf("LongAdder:\t\tрезультат = %,d (ожидалось %,d), время = %,d мс%n",
                counter.longValue(), EXPECTED, elapsed);
        return elapsed;
    }
}
