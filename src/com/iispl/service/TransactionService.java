package com.iispl.service;

import java.util.List;

import com.iispl.entity.Transaction;
import com.iispl.entity.Transaction.Channel;

public interface TransactionService {

    Transaction createTransaction(Transaction transaction);

    List<Transaction> getAllTransactions();

}