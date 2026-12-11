package part1;

/**
 * Программа должна прибавить к счётчику 200 000. Прибавляет меньше.
 * ОЖИДАЕМЫЙ РЕЗУЛЬТАТ:
 * печатается "ИТОГ: OK".
 */
public class LostUpdate {

    static final int THREADS = 2;
    static final int PER_THREAD = 100_000;
    static final int EXPECTED = THREADS * PER_THREAD;
    static final int RUNS = 10;

    static int count;

    /** Прибавление единицы. Внутри то же окно, что и у count++. */
    static synchronized void bump() {
        int value = count;      // чтение
        count = value + 1;      // запись
    }

    public static void main(String[] args) throws Exception {
        System.out.println("потоков: " + THREADS + ", прибавлений на поток: " + PER_THREAD);

        int min = Integer.MAX_VALUE;
        boolean ok = true;
        for (int run = 1; run <= RUNS; run++) {
            count = 0;
            Thread[] threads = new Thread[THREADS];
            for (int i = 0; i < THREADS; i++) {
                threads[i] = new Thread(() -> {
                    for (int k = 0; k < PER_THREAD; k++) {
                        bump();
                    }
                }, "counter-" + i);
                threads[i].start();
            }
            for (Thread t : threads) {
                t.join();
            }
            System.out.printf("прогон %2d: count = %d%n", run, count);
            min = Math.min(min, count);
            if (count != EXPECTED) {
                ok = false;
            }
        }
        System.out.println("ожидалось: " + EXPECTED);
        System.out.println("минимум:   " + min);
        System.out.println("потеряно:  " + (EXPECTED - min));
        System.out.println(ok ? "ИТОГ: OK" : "ИТОГ: ПРОВАЛ");
    }
}
