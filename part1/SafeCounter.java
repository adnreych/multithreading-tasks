import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.LongAdder;

/**
 * B2. Безопасный счётчик, три способа.
 *
 * ЗАДАНИЕ. Одна и та же работа: четыре потока по 250 000 прибавлений.
 * Реализуйте прибавление тремя способами и добейтесь одного результата
 * во всех трёх.
 *
 *   TODO 1. SyncCounter.inc - под монитором.
 *   TODO 2. AtomicCounter.inc - атомарно.
 *   TODO 3. AdderCounter.inc - через LongAdder.
 *   TODO 4. measure - запустить THREADS потоков, дождаться и вернуть значение.
 *
 * ОЖИДАЕМЫЙ РЕЗУЛЬТАТ.
 *   synchronized: 1000000, ... мс
 *   AtomicLong:   1000000, ... мс
 *   LongAdder:    1000000, ... мс
 *   ИТОГ: OK
 */
public class SafeCounter {

    static final int THREADS = 4;
    static final int PER_THREAD = 250_000;
    static final int EXPECTED = THREADS * PER_THREAD;

    /** Общий вид счётчика: разное устройство, один контракт. */
    interface Counter {
        void inc();

        long get();
    }

    /** Вариант 1: монитор. */
    static final class SyncCounter implements Counter {
        private final Object lock = new Object();
        private long value;

        @Override
        public void inc() {
            synchronized (lock) {
                value++;
            }
        }

        @Override
        public long get() {
            synchronized (lock) {
                return value;
            }
        }
    }

    /** Вариант 2: атомарная переменная. */
    static final class AtomicCounter implements Counter {
        private final AtomicLong value = new AtomicLong();

        @Override
        public void inc() {
            // TODO 2: атомарное прибавление.
            value.incrementAndGet();
        }

        @Override
        public long get() {
            return value.get();
        }
    }

    /** Вариант 3: сумматор с разбиением по ячейкам. */
    static final class AdderCounter implements Counter {
        private final LongAdder value = new LongAdder();

        @Override
        public void inc() {
            // TODO 3: прибавление через LongAdder.
            value.increment();
        }

        @Override
        public long get() {
            return value.sum();
        }
    }

    public static void main(String[] args) throws Exception {
        System.out.println("B2. Безопасный счётчик");
        System.out.println("потоков: " + THREADS + ", прибавлений на поток: " + PER_THREAD);

        long sync = measure("synchronized", new SyncCounter());
        long atomic = measure("AtomicLong", new AtomicCounter());
        long adder = measure("LongAdder", new AdderCounter());

        boolean ok = sync == EXPECTED && atomic == EXPECTED && adder == EXPECTED;
        System.out.println("ИТОГ: " + (ok ? "OK" : "ПРОВАЛ"));
    }

    static long measure(String name, Counter counter) throws Exception {
        long start = System.nanoTime();
        List<Thread> threads = threads(THREADS, worker(counter), name + "-");
        for (Thread t : threads) {
            t.start();
        }
        for (Thread t : threads) {
            t.join();
        }
        long ms = (System.nanoTime() - start) / 1_000_000;
        long value = counter.get();
        System.out.printf("%-13s %d, %d мс%n", name + ":", value, ms);
        return value;
    }

    static Runnable worker(Counter counter) {
        return () -> {
            for (int i = 0; i < PER_THREAD; i++) {
                counter.inc();
            }
        };
    }

    static List<Thread> threads(int n, Runnable body, String prefix) {
        List<Thread> list = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            list.add(new Thread(body, prefix + i));
        }
        return list;
    }
}
