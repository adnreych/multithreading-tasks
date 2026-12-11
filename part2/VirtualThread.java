package part2;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Semaphore;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * A6. Виртуальные потоки и лимит базы.
 *
 * ЗАДАНИЕ. Двести заказов обрабатываются виртуальными потоками, каждый
 * делает один вызов базы. База выдерживает четыре одновременных вызова.
 * Программа сообщает, что лимит нарушен.
 * ОЖИДАЕМЫЙ РЕЗУЛЬТАТ:
 * "пик одновременных вызовов: 4", "вызовов: 200",
 * "ИТОГ: OK".
 */
public class VirtualThread {

    static final int LIMIT = 4;
    static final int CALLS = 200;
    static final long LATENCY_MS = 20;

    /** Псевдо-класс для работы с БД: считает одновременные вызовы */
    static final class FakeDb {
        final AtomicInteger current = new AtomicInteger();
        final AtomicInteger peak = new AtomicInteger();
        final AtomicInteger done = new AtomicInteger();
		final Semaphore semaphore = new Semaphore(LIMIT);

        void call() throws InterruptedException {
            semaphore.acquire();
			try {
				int now = current.incrementAndGet();
				peak.accumulateAndGet(now, Math::max);
				try {
					Thread.sleep(LATENCY_MS);
				} finally {
					current.decrementAndGet();
				}
			} finally {
				semaphore.release();
			}
			done.incrementAndGet();
        }
    }

    public static void main(String[] args) throws Exception {
        System.out.println("вызовов: " + CALLS + ", лимит базы: " + LIMIT
                + ", задержка вызова: " + LATENCY_MS + " мс");

        FakeDb db = new FakeDb();
        long start = System.nanoTime();

        List<Thread> threads = new ArrayList<>();
        for (int i = 0; i < CALLS; i++) {
            threads.add(Thread.ofVirtual().name("order-" + i).start(() -> {
                try {
                    db.call();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }));
        }
        for (Thread t : threads) {
            t.join();
        }

        long ms = (System.nanoTime() - start) / 1_000_000;
        int violations = Math.max(0, db.peak.get() - LIMIT);

        System.out.println("пик одновременных вызовов: " + db.peak.get()
                + " (лимит " + LIMIT + ")");
        System.out.println("нарушений: " + violations);
        System.out.println("вызовов выполнено: " + db.done.get() + " из " + CALLS);
        System.out.println("прошло: " + ms + " мс");

        boolean ok = db.peak.get() <= LIMIT && db.done.get() == CALLS;
        System.out.println("ИТОГ: " + (ok ? "OK" : "ПРОВАЛ"));
    }
}
