package org.example;

import java.util.concurrent.atomic.AtomicInteger;

public class SimpleCounter {
    public static void main(String[] args) {
        int[] threadCounts = {1, 100, 1000, 10000};

        for (int numThreads : threadCounts) {
            AtomicInteger counter = new AtomicInteger(0);
            Thread[] threads = new Thread[numThreads];
            long start = System.currentTimeMillis();

            for (int i = 0; i < numThreads; i++) {
                threads[i] = new Thread(() -> {
                    for (int j = 0; j < 10; j++) {
                        counter.incrementAndGet();
                    }
                });
                threads[i].start();
            }

            long end = System.currentTimeMillis();
            System.out.println("Number of threads: " + numThreads);
            System.out.println("Total run time: " + (end - start) + " ms");
        }
    }
}

