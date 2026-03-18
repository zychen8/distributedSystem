package org.example;

import io.swagger.client.ApiClient;
import io.swagger.client.ApiException;
import io.swagger.client.api.DefaultApi;
import io.swagger.client.model.AlbumInfo;
import io.swagger.client.model.AlbumsProfile;
import io.swagger.client.model.ImageMetaData;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;

public class Client2 {
    private final String serverUrl;
    private final AtomicInteger successfulRequests = new AtomicInteger(0);
    private final AtomicInteger failedRequests = new AtomicInteger(0);
    private List<Long> postLatencies = new ArrayList<>();
    private List<Long> getLatencies = new ArrayList<>();
    private List<Long> postTimestamps = new ArrayList<>();
    private List<Long> getTimestamps = new ArrayList<>();

    public Client2(String serverUrl) {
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
        writeLatencyToCSV();
    }

    private void runRequestLoop(int numberOfRequestPairs) {
        DefaultApi api = new DefaultApi(createApiClient());
        File imageFile = new File("./example.jpg");
        AlbumsProfile profile = new AlbumsProfile();

        for (int i = 0; i < numberOfRequestPairs; i++) {
            long postStartTime = System.currentTimeMillis();
            boolean postSuccess = makeRequest(api, imageFile, profile, "POST");
            long postEndTime = System.currentTimeMillis();
            postLatencies.add(postEndTime - postStartTime);
            postTimestamps.add(postEndTime);

            long getStartTime = System.currentTimeMillis();
            boolean getSuccess = makeRequest(api, imageFile, profile, "GET");
            long getEndTime = System.currentTimeMillis();
            getLatencies.add(getEndTime - getStartTime);
            getTimestamps.add(getEndTime);

            if (postSuccess && getSuccess) {
                successfulRequests.incrementAndGet();
            } else {
                failedRequests.incrementAndGet();
            }
        }
    }

    private boolean makeRequest(DefaultApi api, File imageFile, AlbumsProfile profile, String requestType) {
        int retries = 5;
        while (retries > 0) {
            try {
                if (requestType.equals("POST")) {
                    ImageMetaData postResult = api.newAlbum(imageFile, profile);
                    if (postResult == null || postResult.getAlbumID() == null) {
                        throw new ApiException("Invalid POST response");
                    }
                } else if (requestType.equals("GET")) {
                    AlbumInfo albumInfo = api.getAlbumByKey("1"); // Just an example, change to actual ID as needed
                    if (albumInfo == null) {
                        throw new ApiException("Invalid GET response");
                    }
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

        // Calculate and display additional statistics
        calculateAndDisplayStatistics(postLatencies, "POST");
        calculateAndDisplayStatistics(getLatencies, "GET");
    }

    private void calculateAndDisplayStatistics(List<Long> latencies, String requestType) {
        Collections.sort(latencies);

        long minLatency = latencies.get(0);
        long maxLatency = latencies.get(latencies.size() - 1);
        long meanLatency = latencies.stream().mapToLong(Long::longValue).sum() / latencies.size();
        long medianLatency = latencies.get(latencies.size() / 2);
        long p99Latency = latencies.get((int) (latencies.size() * 0.99));

        System.out.println("\n=== " + requestType + " Latency Statistics ===");
        System.out.println("Mean Request Time: " + meanLatency + " ms");
        System.out.println("Median Request Time: " + medianLatency + " ms");
        System.out.println("P99 Request Time: " + p99Latency + " ms");
        System.out.println("Min Request Time: " + minLatency + " ms");
        System.out.println("Max Request Time: " + maxLatency + " ms");
    }

    private void writeLatencyToCSV() {
        String csvFileName = "latency_results.csv";
        try (FileWriter writer = new FileWriter(csvFileName, true)) {
            writer.append("Timestamp,Request Type,Latency (ms)\n");
            for (int i = 0; i < Math.min(postTimestamps.size(), postLatencies.size()); i++) {
                writer.append(postTimestamps.get(i) + ",POST," + postLatencies.get(i) + "\n");
            }
            for (int i = 0; i < Math.min(getTimestamps.size(), getLatencies.size()); i++) {
                writer.append(getTimestamps.get(i) + ",GET," + getLatencies.get(i) + "\n");
            }
        } catch (IOException e) {
            System.err.println("Error writing to CSV file: " + e.getMessage());
        }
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

            Client2 client = new Client2(serverUrl);
            client.runPerformanceTest(threadGroupSize, numThreadGroups, delay);
        } catch (NumberFormatException e) {
            System.err.println("Error: Invalid number format in arguments");
            System.exit(1);
        }
    }
}
