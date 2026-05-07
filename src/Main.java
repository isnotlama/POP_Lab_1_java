public class Main {
    static class Worker extends Thread {
        private final int id;
        private final double step;
        private volatile boolean stopRequested = false;

        private double sum = 0;
        private long count = 0;

        public Worker(int id, double step) {
            this.id = id;
            this.step = step;
        }

        public void requestStop() {
            stopRequested = true;
        }

        @Override
        public void run() {
            double current = 0;

            while (!stopRequested) {
                sum += current;
                count++;
                current += step;

                try {
                    Thread.sleep(1);
                } catch (InterruptedException e) {
                    interrupt();
                    break;
                }
            }

            System.out.println("Thread #" + id + ": sum = " + sum + ", number of elements = " + count);
        }
    }

    static class Controller extends Thread {
        private final Worker[] workers;
        private final int baseDelay;

        public Controller(Worker[] workers, int baseDelay) {
            this.workers = workers;
            this.baseDelay = baseDelay;
        }

        @Override
        public void run() {
            for (int i = 0; i < workers.length; i++) {
                try {
                    Thread.sleep(baseDelay);
                } catch (InterruptedException e) {
                    interrupt();
                    break;
                }

                System.out.println("Controller thread: stop allowed for thread #" + workers[i].id);
                workers[i].requestStop();
            }
        }
    }

    public static void main(String[] args) {
        java.util.Scanner scanner = new java.util.Scanner(System.in);

        System.out.print("Enter number of threads: ");
        int threadCount = scanner.nextInt();

        System.out.print("Enter sequence step: ");
        double step = scanner.nextDouble();

        System.out.print("Enter base delay (ms): ");
        int baseDelay = scanner.nextInt();

        Worker[] workers = new Worker[threadCount];

        for (int i = 0; i < threadCount; i++) {
            workers[i] = new Worker(i + 1, step);
            workers[i].start();
        }

        Controller controller = new Controller(workers, baseDelay);
        controller.start();

        for (Worker worker : workers) {
            try {
                worker.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        try {
            controller.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        System.out.println();
        System.out.println("All threads have finished.");
    }
}