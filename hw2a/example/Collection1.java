package org.example;

import java.util.ArrayList;
import java.util.Vector;

public class Collection1 {
    public static void main(String[] args) {
        int[] ns = {100000, 1000000, 10000000};
        for (int n: ns) {
            System.out.println("Runtime for " + n);
            long start = System.currentTimeMillis();
            ArrayList<Integer> list = new ArrayList<>();
            for (int i = 0; i < n; i++) list.add(i);
            System.out.println("ArrayList: " + (System.currentTimeMillis() - start) + " ms");

            start = System.currentTimeMillis();
            Vector<Integer> vec = new Vector<>();
            for (int i = 0; i < n; i++) vec.add(i);
            System.out.println("Vector: " + (System.currentTimeMillis() - start) + " ms");
        }
    }
}
