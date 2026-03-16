package com.iispl.service;

import java.util.List;

import com.iispl.dao.TransactionDao;
import com.iispl.dao.TransactionDaoImpl;
import com.iispl.entity.Transaction;
import com.iispl.entity.Transaction.Channel;

public class TransactionServiceImpl implements TransactionService {

    private final TransactionDao transactionDao = new TransactionDaoImpl();

    @Override
    public Transaction createTransaction(Transaction transaction) {

        transactionDao.saveTransaction(transaction);

        return transaction;

    }

    @Override
    public List<Transaction> getAllTransactions() {

        return transactionDao.getAllTransactions();

    }

}