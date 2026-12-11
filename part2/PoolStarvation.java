package part2;

import java.util.concurrent.*;

/**
 *
 * ЗАДАНИЕ. Решить две задачи:
 * 1. задача из nested() не выполняется за заданное время.
 * 2. в методе lostException() не видна реальная причина исключения

 * ОЖИДАЕМЫЙ РЕЗУЛЬТАТ:
 * результат: 43",
 * "причина: java.lang.IllegalStateException: сломалось",
 * "ИТОГ: OK".
 */
public class PoolStarvation {

    static final int TIMEOUT_MS = 2000;

    public static void main(String[] args) throws Exception {
        System.out.println("A5. Пул, который сам себя ждёт");

        boolean nestedOk = nested();
        boolean lostOk = lostException();
        System.out.println(nestedOk && lostOk ? "ИТОГ: OK" : "ИТОГ: ПРОВАЛ");
    }

    /** Внешняя задача считает подзадачу сама, а не ждёт её из того же пула. */
    static boolean nested() throws Exception {
        try (ExecutorService pool = Executors.newFixedThreadPool(1)) {
            Future<Integer> outer = pool.submit(() -> {
                int inner = 42;                 // было pool.submit(() -> 42).get()
                return inner + 1;
            });
            try {
                int result = outer.get(TIMEOUT_MS, TimeUnit.MILLISECONDS);
                System.out.println("результат: " + result);
                return result == 43;
            } catch (TimeoutException e) {
                System.out.println("задача не завершилась за " + TIMEOUT_MS + " мс");
                outer.cancel(true);
                return false;
            }
        }
    }

    /** Исключение задачи вычитывается из Future и печатается с причиной. */
    static boolean lostException() throws Exception {
        try (ExecutorService pool = Executors.newFixedThreadPool(1)) {
            Future<?> f = pool.submit(() -> {
                throw new IllegalStateException("сломалось");
            });
            f.get();                             // единственное место, где видно причину
            return true;
        } catch (ExecutionException e) {
            System.out.println("причина: " + e.getCause());
            return true;
        }
    }
}
