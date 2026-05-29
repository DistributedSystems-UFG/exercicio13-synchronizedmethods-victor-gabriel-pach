
class sincronizado {

    private int c = 0;

    public synchronized void increment() {
        c++;
    }

    public synchronized void decrement() {
        c--;
    }

    public synchronized int value() {
        return c;
    }
}

public class teste_comparativo {

    private static final int THREAD_COUNT         = 4;
    private static final int OPERATIONS_PER_THREAD = 100_000;

    // ---------- versão sem sync ----------

    static class dessincronizado {
        private int c = 0;
        public void increment() { c++; }
        public void decrement() { c--; }
        public int value()      { return c; }
    }

    // ---------- versão com sync ----------

    static class sincronizado {
        private int c = 0;
        public synchronized void increment() { c++; }
        public synchronized void decrement() { c--; }
        public synchronized int value()      { return c; }
    }

    interface SimpleCounter {
        void increment();
        void decrement();
        int value();
    }

    static long[] runTest(SimpleCounter counter, String label)
            throws InterruptedException {

        Thread[] threads = new Thread[THREAD_COUNT];
        Runnable task = () -> {
            for (int i = 0; i < OPERATIONS_PER_THREAD; i++) {
                counter.increment();
                counter.decrement();
            }
        };

        for (int i = 0; i < THREAD_COUNT; i++)
            threads[i] = new Thread(task, "Worker-" + i);

        long start = System.currentTimeMillis();
        for (Thread t : threads) t.start();
        for (Thread t : threads) t.join();
        long elapsed = System.currentTimeMillis() - start;

        int finalValue = counter.value();
        boolean consistent = finalValue == 0;

        System.out.printf("%n=== %s ===%n", label);
        System.out.printf("  Threads           : %d%n", THREAD_COUNT);
        System.out.printf("  Ops por thread    : %,d (inc) + %,d (dec)%n",
                OPERATIONS_PER_THREAD, OPERATIONS_PER_THREAD);
        System.out.printf("  Valor esperado    : 0%n");
        System.out.printf("  Valor obtido      : %d%n", finalValue);
        System.out.printf("  Consistente?      : %s%n",
                consistent ? "✓ SIM" : "✗ NÃO — race condition detectada!");
        System.out.printf("  Tempo de execução : %d ms%n", elapsed);

        return new long[]{ finalValue, elapsed };
    }

    // ---------- main ----------

    public static void main(String[] args) throws InterruptedException {

        System.out.println("Teste de consistência: sync vs unsync");

        // Adaptadores para a interface SimpleCounter
        dessincronizado unsync = new dessincronizado();
        long[] resU = runTest(
            new SimpleCounter() {
                public void increment() { unsync.increment(); }
                public void decrement() { unsync.decrement(); }
                public int value()      { return unsync.value(); }
            },
            "dessincronizado (SEM synchronized)"
        );

        sincronizado sync = new sincronizado();
        long[] resS = runTest(
            new SimpleCounter() {
                public void increment() { sync.increment(); }
                public void decrement() { sync.decrement(); }
                public int value()      { return sync.value(); }
            },
            "sincronizado (COM synchronized)"
        );
    }
}
