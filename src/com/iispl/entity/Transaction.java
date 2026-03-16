package com.iispl.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.iispl.utility.TransactionUtility;
import com.iispl.utility.ValidationUtility;

public final class Transaction {

    private final String txnId;
    private final Channel channel;
    private final BigDecimal amount;
    private final LocalDateTime txnTime;
    private final DrCr drCr;
    private final Status status;
    
    public enum Channel {
        ATM,
        UPI,
        POS,
        NETBANKING
    }

    public enum Status {
        SUCCESS,
        FAILED
    }

    public enum DrCr {
        DEBIT,
        CREDIT
    }

    public Transaction(String txnId,
                       Channel channel,
                       BigDecimal amount,
                       LocalDateTime txnTime,
                       DrCr drCr,
                       Status status) {

        this.txnId = ValidationUtility.requireNonBlank(txnId, "txnId");
        this.channel = ValidationUtility.requireNonNull(channel, "Channel");
        this.amount = ValidationUtility.requireNonNullAmount(amount, "Amount");
        this.txnTime = ValidationUtility.requireNonNull(txnTime, "Transaction Time");
        this.drCr = ValidationUtility.requireNonNull(drCr, "Debit/Credit Type");
        this.status = ValidationUtility.requireNonNull(status, "Status");
    }

    public String getTxnId() {
        return txnId;
    }

    public Channel getChannel() {
        return channel;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public LocalDateTime getTxnTime() {
        return txnTime;
    }

    public DrCr getDrCr() {
        return drCr;
    }

    public Status getStatus() {
        return status;
    }

    @Override
    public String toString() {
        return "Transaction{" +
                "txnId='" + txnId + '\'' +
                ", channel=" + channel +
                ", amount=" + amount +
                ", txnTime=" + txnTime +
                ", drCr=" + drCr +
                ", status=" + status +
                '}';
    }

}