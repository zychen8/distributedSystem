package org.example;

import io.swagger.client.ApiClient;
import io.swagger.client.ApiException;
import io.swagger.client.api.DefaultApi;
import io.swagger.client.model.AlbumInfo;
import io.swagger.client.model.AlbumsProfile;
import io.swagger.client.model.ImageMetaData;

import java.io.File;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;

public class Client1 {
    private final String serverUrl;
    private final AtomicInteger successfulRequests = new AtomicInteger(0);
    private final AtomicInteger failedRequests = new AtomicInteger(0);

    public Client1(String serverUrl) {
        this.serverUrl = serverUrl;
    }

    public void runPerformanceTest(int threadGroupSize, int numThreadGroups, int delay) {
        System.out.println("\n=== Starting Performance Test ===");
        System.out.println("Thread Group Size: " + threadGroupSize);
        System.out.println("Number of Thread Groups: " + numThreadGroups);
        System.out.println("Delay: " + delay + " seconds");
        System.out.println("Server URL: " + serverUrl);

        successfulRequests.set(0);
        failedRequests.set(0);

        File imageFile = new File("example.jpg");
        if (!imageFile.exists()) {
            System.err.println("Error: Image file not found!");
            return;
        }

        long startTime = System.currentTimeMillis();
        CountDownLatch testLatch = new CountDownLatch(threadGroupSize * numThreadGroups);

        for (int group = 0; group < numThreadGroups; group++) {
            if (group > 0) {
                try {
                    Thread.sleep(delay * 1000L);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
            }

            for (int thread = 0; thread < threadGroupSize; thread++) {
                new Thread(() -> {
                    try {
                        runRequestLoop(1000);
                    } finally {
                        testLatch.countDown();
                    }
                }).start();
            }
        }

        try {
            testLatch.await();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return;
        }

        long endTime = System.currentTimeMillis();
        printResults(startTime, endTime);
    }

    private void runRequestLoop(int numberOfRequestPairs) {
        DefaultApi api = new DefaultApi(createApiClient());
        File imageFile = new File("./example.jpg");
        AlbumsProfile profile = new AlbumsProfile();

        for (int i = 0; i < numberOfRequestPairs; i++) {
            boolean success = makeRequest(api, imageFile, profile);
            if (success) {
                successfulRequests.incrementAndGet();
            } else {
                failedRequests.incrementAndGet();
            }
        }
    }

    private boolean makeRequest(DefaultApi api, File imageFile, AlbumsProfile profile) {
        int retries = 5;
        while (retries > 0) {
            try {
                ImageMetaData postResult = api.newAlbum(imageFile, profile);
                if (postResult == null || postResult.getAlbumID() == null) {
                    throw new ApiException("Invalid POST response");
                }

                AlbumInfo albumInfo = api.getAlbumByKey(postResult.getAlbumID());
                if (albumInfo == null) {
                    throw new ApiException("Invalid GET response");
                }

                return true;
            } catch (ApiException e) {
                if (e.getCode() >= 400 && e.getCode() < 600 && retries > 1) {
                    retries--;
                    try {
                        Thread.sleep(100);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        return false;
                    }
                    continue;
                }
                return false;
            }
        }
        return false;
    }

    private ApiClient createApiClient() {
        ApiClient apiClient = new ApiClient();
        apiClient.setBasePath(serverUrl);
        return apiClient;
    }

    private void printResults(long startTime, long endTime) {
        long wallTime = (endTime - startTime) / 1000;
        int totalRequestPairs = successfulRequests.get() + failedRequests.get();
        int totalRequests = totalRequestPairs * 2;
        double throughput = (double) totalRequests / wallTime;

        System.out.println("\n=== Test Results ===");
        System.out.println("Wall Time: " + wallTime + " seconds");
        System.out.println("Total Requests: " + totalRequests);
        System.out.println("Successful Requests: " + (successfulRequests.get() * 2));
        System.out.println("Failed Requests: " + (failedRequests.get() * 2));
        System.out.println("Throughput: " + String.format("%.2f", throughput) + " requests/second");
    }

    public static void main(String[] args) {
        if (args.length != 4) {
            System.out.println("Usage: java Client1 <threadGroupSize> <numThreadGroups> <delay> <serverUrl>");
            System.exit(1);
        }

        try {
            int threadGroupSize = Integer.parseInt(args[0]);
            int numThreadGroups = Integer.parseInt(args[1]);
            int delay = Integer.parseInt(args[2]);
            String serverUrl = args[3];

            Client1 client = new Client1(serverUrl);
            client.runPerformanceTest(threadGroupSize, numThreadGroups, delay);
        } catch (NumberFormatException e) {
            System.err.println("Error: Invalid number format in arguments");
            System.exit(1);
        }
    }
}
