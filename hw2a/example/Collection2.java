package org.example;

import java.util.Collections;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class Collection2 {
    public static void main(String[] args) throws InterruptedException {
        int numElements = 100000;
        int numThreads = 100;

        System.out.println("Single thread:");
        singleThread(new Hashtable<>(), numElements, "Hashtable");
        singleThread(new HashMap<>(), numElements, "HashMap");
        singleThread(new ConcurrentHashMap<>(), numElements, "ConcurrentHashMap");

        System.out.println("\nMulti-thread:");
        multiThread(new Hashtable<>(), numThreads, numElements, "Hashtable");
        multiThread(Collections.synchronizedMap(new HashMap<>()), numThreads, numElements, "Synchronized HashMap");
        multiThread(new ConcurrentHashMap<>(), numThreads, numElements, "ConcurrentHashMap");
    }

    private static void singleThread(Map<Integer, Integer> map, int numElements, String mapName) {
        long start = System.currentTimeMillis();
        for (int i = 0; i < numElements; i++) {
            map.put(i, i);
        }
        System.out.println(mapName + ": " + (System.currentTimeMillis() - start) + " ms");
    }

    private static void multiThread(Map<Integer, Integer> map, int numThreads, int numElements, String mapName) {
        Thread[] threads = new Thread[numThreads];
        long start = System.currentTimeMillis();

        for (int i = 0; i < numThreads; i++) {
            threads[i] = new Thread(() -> {
                for (int j = 0; j < numElements; j++) {
                    map.put(j, j);
                }
            });
            threads[i].start();
        }
        System.out.println(mapName + ": " + (System.currentTimeMillis() - start) + " ms");
    }
}
