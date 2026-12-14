package com.example.product.server;

import com.example.product.*;
import com.example.product.repository.ProductRepository;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;

public class ProductServiceImpl extends ProductServiceGrpc.ProductServiceImplBase {
    private final ProductRepository repository;

    public ProductServiceImpl(ProductRepository repository) {
        this.repository = repository;
    }

    @Override
    public void getProduct(ProductRequest request, StreamObserver<Product> observer) {
        int id = request.getProductId();
        // Only the deadline demo requests this ID with a two-second limit.
        if (id == 107 && Boolean.getBoolean("demo.delay")) {
            try {
                Thread.sleep(3000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                observer.onError(Status.CANCELLED.withCause(e).asRuntimeException());
                return;
            }
            if (io.grpc.Context.current().isCancelled()) {
                return;
            }
        }
        Product product = repository.findById(id).orElse(null);
        if (product == null) {
            observer.onError(Status.NOT_FOUND.withDescription("Unknown ID " + id)
                .asRuntimeException());
            return;
        }
        observer.onNext(product);
        observer.onCompleted();
    }

    @Override
    public void getAvailableProducts(ProductListRequest request,
                                     StreamObserver<ProductListResponse> observer) {
        ProductListResponse response = ProductListResponse.newBuilder()
            .addAllProducts(repository.findAvailable()).build();
        observer.onNext(response);
        observer.onCompleted();
    }

    @Override
    public void streamProducts(ProductListRequest request, StreamObserver<Product> observer) {
        try {
            for (Product product : repository.findAvailable()) {
                if (io.grpc.Context.current().isCancelled()) {
                    return;
                }
                observer.onNext(product);
            }
        } catch (RuntimeException e) {
            observer.onError(Status.INTERNAL.withDescription("Streaming failed")
                .withCause(e).asRuntimeException());
            return;
        }
        observer.onCompleted();
    }
}
