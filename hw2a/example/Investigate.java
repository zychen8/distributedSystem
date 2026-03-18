package org.example;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.util.ArrayList;
import java.util.List;

public class Investigate {
    public static void main(String[] args) {
        int numThreads = 500;
        int stringsPerThread = 2000;

        System.out.println("Write immediately");
        long start1 = System.currentTimeMillis();
        writeImmediately(numThreads, stringsPerThread);
        System.out.println("Runtime: " + (System.currentTimeMillis() - start1) + " ms");

        System.out.println("Write after thread finishes");
        long start2 = System.currentTimeMillis();
        writeAfterThread(numThreads, stringsPerThread);
        System.out.println("Runtime: " + (System.currentTimeMillis() - start2) + " ms");

        System.out.println("Write from shared collection");
        long start3 = System.currentTimeMillis();
        writeFromSharedCollection(numThreads, stringsPerThread);
        System.out.println("Runtime: " + (System.currentTimeMillis() - start3) + " ms");
    }

    static void writeImmediately(int numThreads, int stringsPerThread) {
        Thread[] threads = new Thread[numThreads];
        for (int i = 0; i < numThreads; i++) {
            int threadId = i;
            threads[i] = new Thread(new Runnable() {
                public void run() {
                    BufferedWriter writer;
                    try {
                        writer = new BufferedWriter(new FileWriter("output1.txt", true));
                        for (int j = 0; j < stringsPerThread; j++) {
                            writer.write(System.currentTimeMillis() + ", " + threadId + ", " + j + "\n");
                        }
                        writer.close();
                    } catch (Exception e) {
                    }
                }
            });
            threads[i].start();
        }
    }

    static void writeAfterThread(int numThreads, int stringsPerThread) {
        Thread[] threads = new Thread[numThreads];
        for (int i = 0; i < numThreads; i++) {
            int threadId = i;
            threads[i] = new Thread(new Runnable() {
                public void run() {
                    List<String> data = new ArrayList<>();
                    for (int j = 0; j < stringsPerThread; j++) {
                        data.add(System.currentTimeMillis() + ", " + threadId + ", " + j);
                    }
                    BufferedWriter writer;
                    try {
                        writer = new BufferedWriter(new FileWriter("output2.txt", true));
                        for (String line : data) {
                            writer.write(line + "\n");
                        }
                        writer.close();
                    } catch (Exception e) {
                    }
                }
            });
            threads[i].start();
        }
    }

    static void writeFromSharedCollection(int numThreads, int stringsPerThread) {
        List<String> sharedData = new ArrayList<>();
        Thread[] threads = new Thread[numThreads];
        for (int i = 0; i < numThreads; i++) {
            int threadId = i;
            threads[i] = new Thread(new Runnable() {
                public void run() {
                    for (int j = 0; j < stringsPerThread; j++) {
                        sharedData.add(System.currentTimeMillis() + ", " + threadId + ", " + j);
                    }
                }
            });
            threads[i].start();
        }
        BufferedWriter writer;
        try {
            writer = new BufferedWriter(new FileWriter("output3.txt"));
            for (String line : sharedData) {
                writer.write(line + "\n");
            }
            writer.close();
        } catch (Exception e) {
        }
    }
}
