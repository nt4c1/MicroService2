package com.example.transaction.grpcService;

import com.ecommerce.transaction.proto.*;
import com.example.transaction.service.TransactionService;
import io.grpc.stub.StreamObserver;
import io.micronaut.grpc.annotation.GrpcService;
import jakarta.inject.Singleton;

@GrpcService
public class TransactionGrpcServiceImpl
        extends TransactionServiceGrpc.TransactionServiceImplBase {

    private final TransactionService service;

    public TransactionGrpcServiceImpl(TransactionService service) {
        this.service = service;
    }

    @Override
    public void createTransaction(CreateTransactionRequest request,
                                  StreamObserver<TransactionResponse> responseObserver) {

        var tx = service.createTransaction(request.getProductId(),
                request.getQuantity());

        responseObserver.onNext(
                TransactionResponse.newBuilder()
                        .setId(tx.getId())
                        .setProductId(tx.getProductId())
                        .setQuantity(tx.getQuantity())
                        .setTotalAmount(tx.getTotalAmount())
                        .build()
        );

        responseObserver.onCompleted();
    }

    @Override
    public void getTransaction(GetTransactionRequest request,
                               StreamObserver<TransactionResponse> responseObserver) {

        var tx = service.getTransaction(request.getId());

        responseObserver.onNext(
                TransactionResponse.newBuilder()
                        .setId(tx.getId())
                        .setProductId(tx.getProductId())
                        .setQuantity(tx.getQuantity())
                        .setTotalAmount(tx.getTotalAmount())
                        .build()
        );

        responseObserver.onCompleted();
    }

    @Override
    public void listTransactions(ListTransactionRequest request,
                                 StreamObserver<PaginatedTransactionResponse> responseObserver) {

        var pageResult = service.listTransactions(request.getPage(), request.getSize());

        var builder = PaginatedTransactionResponse.newBuilder()
                .setPage(pageResult.getPage())
                .setSize(pageResult.getSize())
                .setTotalElements(pageResult.getTotalElements())
                .setTotalPages(pageResult.getTotalPages());

        pageResult.getContent().forEach(tx ->
                builder.addContent(
                        TransactionResponse.newBuilder()
                                .setId(tx.getId())
                                .setProductId(tx.getProductId())
                                .setQuantity(tx.getQuantity())
                                .setTotalAmount(tx.getTotalAmount())
                                .build()
                )
        );

        responseObserver.onNext(builder.build());
        responseObserver.onCompleted();
    }
}