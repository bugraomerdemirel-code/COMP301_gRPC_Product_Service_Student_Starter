package com.example.product.client;

import com.example.product.*;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import java.util.HexFormat;
import java.util.Iterator;
import java.util.concurrent.TimeUnit;

public class ProductClient {
    public static final String HOST = "localhost";
    public static final int PORT = 9090;

    private static ProductRequest request(int id) {
        return ProductRequest.newBuilder().setProductId(id).build();
    }

    private static void display(Product p) {
        System.out.printf("%d | %s | %s | %.2f | available=%b | %s | rating=%.1f%n",
            p.getProductId(), p.getName(), p.getDescription(), p.getPrice(),
            p.getAvailable(), p.getCategory(), p.getRating());
    }

    private static void checkSerialization() throws Exception {
        byte[] data = request(150).toByteArray();
        String hex = HexFormat.ofDelimiter(" ").withUpperCase().formatHex(data);
        int decoded = ProductRequest.parseFrom(data).getProductId();
        System.out.println("Hex: " + hex);
        System.out.println("Decoded ID: " + decoded);
        if (!hex.equals("08 96 01") || decoded != 150) {
            throw new IllegalStateException("Serialization check failed");
        }
    }

    public static void main(String[] args) throws Exception {
        checkSerialization();
        ManagedChannel channel = ManagedChannelBuilder.forAddress(HOST, PORT)
            .usePlaintext().build();
        try {
            var stub = ProductServiceGrpc.newBlockingStub(channel);
            System.out.println("GetProduct");
            for (int id : new int[]{101, 102, 103}) {
                display(stub.getProduct(request(id)));
            }

            try {
                stub.getProduct(request(999));
                throw new IllegalStateException("Expected NOT_FOUND");
            } catch (StatusRuntimeException e) {
                if (e.getStatus().getCode() != Status.Code.NOT_FOUND) {
                    throw e;
                }
                System.out.println("ID 999: NOT_FOUND");
            }

            System.out.println("Deadline test (ID 107)");
            try {
                display(stub.withDeadlineAfter(2, TimeUnit.SECONDS).getProduct(request(107)));
            } catch (StatusRuntimeException e) {
                if (e.getStatus().getCode() != Status.Code.DEADLINE_EXCEEDED) {
                    throw e;
                }
                System.out.println("ID 107: DEADLINE_EXCEEDED");
            }

            ProductListRequest empty = ProductListRequest.getDefaultInstance();
            System.out.println("GetAvailableProducts");
            for (Product product : stub.getAvailableProducts(empty).getProductsList()) {
                display(product);
            }

            System.out.println("StreamProducts");
            Iterator<Product> stream = stub.streamProducts(empty);
            while (stream.hasNext()) {
                display(stream.next());
            }
        } finally {
            channel.shutdown();
            if (!channel.awaitTermination(5, TimeUnit.SECONDS)) {
                channel.shutdownNow();
            }
        }
    }
}
