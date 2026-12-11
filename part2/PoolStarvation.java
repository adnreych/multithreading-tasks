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
        boolean nestedOk = nested();
        boolean lostOk = lostException();
        System.out.println(nestedOk && lostOk ? "ИТОГ: OK" : "ИТОГ: ПРОВАЛ");
    }

    static boolean nested() throws Exception {
        ForkJoinPool pool = new ForkJoinPool(1);
        try {
            Future<Integer> outer = pool.submit(() -> {
                Future<Integer> inner = pool.submit(() -> 42);
                return inner.get() + 1;         // ждём задачу из того же пула
            });
            try {
                int result = outer.get(TIMEOUT_MS, TimeUnit.MILLISECONDS);
                System.out.println("результат: " + result);
                return result == 43;
            } catch (TimeoutException e) {
                System.out.println("задача не завершилась за " + TIMEOUT_MS + " мс:"
                        + " единственный поток пула ждёт подзадачу, которую сам же должен выполнить");
                outer.cancel(true);
                return false;
            }
        } finally {
            pool.shutdownNow();
        }
    }

    static boolean lostException() throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(1);
        try {
			Future<?> f = pool.submit(() -> {
                throw new IllegalStateException("сломалось");
            });                                  // Future никто не читает
            pool.shutdown();
            pool.awaitTermination(TIMEOUT_MS, TimeUnit.MILLISECONDS);
            try {
				f.get();
				return false;
			} catch (ExecutionException e) {
                Throwable cause = e.getCause();
                System.out.println("причина: " + cause);
                return cause instanceof IllegalStateException
                        && "сломалось".equals(cause.getMessage());
			}
        } finally {
            pool.shutdownNow();
        }
    }
}
