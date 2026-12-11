package part1;

/**
 *
 * ЗАДАНИЕ. Поток должен остановиться, когда main выставляет флаг.
 * Он не останавливается.
 *
 * ОЖИДАЕМЫЙ РЕЗУЛЬТАТ:
 * "рабочий поток увидел stop", "ИТОГ: OK".
 */
public class StopFlag {

    static final long WORK_MS = 1000;
    static final long JOIN_MS = 2000;

    volatile static boolean stop;

    public static void main(String[] args) throws Exception {
        Thread worker = new Thread(() -> {
            long spins = 0;
            while (!stop) {
                spins++;
            }
            System.out.println("рабочий поток увидел stop, прокруток: " + spins);
        }, "spin");
        worker.setDaemon(true);
        worker.start();

        Thread.sleep(WORK_MS);
        System.out.println("main: stop = true, дальше join(" + JOIN_MS + " мс)");
        stop = true;

        worker.join(JOIN_MS);
        if (worker.isAlive()) {
            System.out.println("рабочий поток не остановился за " + JOIN_MS + " мс");
            for (StackTraceElement e : worker.getStackTrace()) {
                System.out.println("    " + e);
            }
            System.out.println("ИТОГ: ПРОВАЛ");
        } else {
            System.out.println("ИТОГ: OK");
        }
    }
}
