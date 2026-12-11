package part2;

import java.lang.management.ManagementFactory;
import java.lang.management.ThreadInfo;
import java.lang.management.ThreadMXBean;
import java.util.concurrent.CountDownLatch;

/**
 *
 * ЗАДАНИЕ. Два перевода (взаимно со счета и на счет) идут навстречу друг другу и не заканчиваются.
 *
 * ОЖИДАЕМЫЙ РЕЗУЛЬТАТ:
 * "дедлока нет", все переводы прошли, "сумма по счетам: 2000",
 * "ИТОГ: OK".
 */
public class Deadlock {

    static final int TRANSFERS = 10;
    static final int AMOUNT = 1;
    static final long JOIN_MS = 3000;

    static final class Account {
        final String name;  // всегда уникальное
        final Object lock = new Object();
        int balance;

        Account(String name, int balance) {
            this.name = name;
            this.balance = balance;
        }

        int compare(Account epsilon) {
            String[] arr = {this.name, epsilon.name};
            int minLength = Math.min(arr[0].length(), arr[1].length());

            for (int i = 0; i < minLength; i++) {
                int value = Character.compare(arr[0].charAt(i), arr[1].charAt(i));
                if (value == 0) {
                    continue;
                } else if (value < 0) {
                    return -1;
                } else {
                    return 1;
                }
            }

            throw new IllegalArgumentException("Incorrect name");
        }
    }

    static void transfer(Account from, Account to, int amount) {
        int v = from.compare(to);
        Account start = null;
        Account end = null;
        switch (v) {
            case -1:
                start = from;
                end = to;
                break;
            case 1:
                start = to;
                end = from;
                break;
            case 0:
                return;
        }

        synchronized (start.lock) {
            sleep(100); // работа, ради которой держим первый монитор

            synchronized (end.lock) {
                from.balance -= amount;
                to.balance += amount;
            }
        }
    }

    static void sleep(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    static void await(CountDownLatch latch) {
        try {
            latch.await();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public static void main(String[] args) throws Exception {
        Account a = new Account("A", 1000);
        Account b = new Account("B", 1000);
        CountDownLatch start = new CountDownLatch(1);

        Thread t1 = new Thread(() -> {
            await(start);
            for (int i = 0; i < TRANSFERS; i++) {
                transfer(a, b, AMOUNT);
            }
        }, "A->B");
        Thread t2 = new Thread(() -> {
            await(start);
            for (int i = 0; i < TRANSFERS; i++) {
                transfer(b, a, AMOUNT);
            }
        }, "B->A");
        t1.setDaemon(true);
        t2.setDaemon(true);
        t1.start();
        t2.start();
        start.countDown();

        long deadline = System.currentTimeMillis() + JOIN_MS;
        t1.join(Math.max(1, deadline - System.currentTimeMillis()));
        t2.join(Math.max(1, deadline - System.currentTimeMillis()));

        boolean stuck = t1.isAlive() || t2.isAlive();
        ThreadMXBean mx = ManagementFactory.getThreadMXBean();
        long[] ids = mx.findDeadlockedThreads();
        if (ids != null) {
            System.out.println("найдено потоков в дедлоке: " + ids.length);
            for (ThreadInfo info : mx.getThreadInfo(ids)) {
                System.out.println("    " + info.getThreadName()
                        + " ждёт монитор " + info.getLockName()
                        + ", его держит " + info.getLockOwnerName());
            }
        } else {
            System.out.println("дедлока нет");
        }
        System.out.println("сумма по счетам: " + (a.balance + b.balance) + " (было 2000)");
        System.out.println(stuck || ids != null ? "ИТОГ: ПРОВАЛ" : "ИТОГ: OK");
    }
}
