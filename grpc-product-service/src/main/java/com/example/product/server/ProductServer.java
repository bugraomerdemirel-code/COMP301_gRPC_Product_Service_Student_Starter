package com.example.product.server;

import com.example.product.repository.ProductRepository;
import io.grpc.Server;
import io.grpc.ServerBuilder;

public class ProductServer {
    public static final int PORT = 9090;

    public static void main(String[] args) throws Exception {
        ProductRepository repository = new ProductRepository();
        Server server = ServerBuilder.forPort(PORT)
            .addService(new ProductServiceImpl(repository))
            .build().start();
        Runtime.getRuntime().addShutdownHook(new Thread(server::shutdown));
        System.out.println("ProductServer running on localhost:" + PORT);
        System.out.println("Delay for ID 107: " + Boolean.getBoolean("demo.delay"));
        server.awaitTermination();
    }
}
