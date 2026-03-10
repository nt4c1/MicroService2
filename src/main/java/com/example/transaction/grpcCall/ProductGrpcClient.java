package com.example.transaction.grpcCall;

import com.ecommerce.product.proto.GetProductRequest;
import com.ecommerce.product.proto.ProductResponse;
import com.ecommerce.product.proto.ProductServiceGrpc;

import io.grpc.ManagedChannel;
import io.micronaut.grpc.annotation.GrpcChannel;
import jakarta.inject.Singleton;

@Singleton
public class ProductGrpcClient {

    private final ProductServiceGrpc.ProductServiceBlockingStub stub;

    public ProductGrpcClient(@GrpcChannel("product-service") ManagedChannel channel) {
        // create the blocking stub from the managed channel
        this.stub = ProductServiceGrpc.newBlockingStub(channel);
    }

    public ProductResponse getProduct(Long productId) {
        return stub.getProduct(
                GetProductRequest.newBuilder()
                        .setId(productId)
                        .build()
        );
    }
}