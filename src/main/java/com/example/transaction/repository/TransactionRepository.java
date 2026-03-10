package com.example.transaction.repository;

import com.example.transaction.entity.Transaction;
import io.micronaut.data.annotation.Repository;
import io.micronaut.data.repository.PageableRepository;

@Repository
public interface TransactionRepository extends PageableRepository<Transaction, Long> {
}
