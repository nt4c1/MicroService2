package com.example.transaction.service;

import com.ecommerce.transaction.proto.TransactionServiceGrpc;
import com.example.transaction.dto.PaginatedResult;
import com.example.transaction.entity.Transaction;
import com.example.transaction.grpcCall.ProductGrpcClient;
import com.example.transaction.repository.TransactionRepository;
import jakarta.inject.Singleton;

import com.example.transaction.util.RedisUtil;


import io.micronaut.data.model.Pageable;
import io.micronaut.data.model.Page;
import jakarta.transaction.Transactional;

@Singleton
public class TransactionService {

    private final TransactionRepository repository;
    private final ProductGrpcClient productClient;
    private final RedisUtil redisUtil;

    public TransactionService(TransactionRepository repository,
                              ProductGrpcClient productClient,
                              RedisUtil redisUtil) {
        this.repository = repository;
        this.productClient = productClient;
        this.redisUtil = redisUtil;
    }

    @Transactional
    public Transaction createTransaction(Long productId, int quantity) {

        var product = productClient.getProduct(productId);

        if (product == null || product.getId() == 0) {
            throw new RuntimeException("Product not found");
        }

        double totalAmount = product.getPrice() * quantity;

        Transaction tx = new Transaction();
        tx.setProductId(productId);
        tx.setQuantity(quantity);
        tx.setTotalAmount(totalAmount);

        Transaction saved = repository.save(tx);

        redisUtil.set("transaction:" + saved.getId(), saved, 600);

        return saved;
    }

    public Transaction getTransaction(Long id) {

        Transaction cached = redisUtil.get("transaction:" + id, Transaction.class);
        if (cached != null) return cached;

        Transaction tx = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Transaction not found"));

        redisUtil.set("transaction:" + id, tx, 600);

        return tx;
    }

    public PaginatedResult<Transaction> listTransactions(int page, int size) {
        Page<Transaction> txPage = repository.findAll(Pageable.from(page, size));
        return new PaginatedResult<>(txPage);
    }
}