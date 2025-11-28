package com.example.demo.model;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Date;

@Data
@Document(collection = "transactions")
public class Transaction {

    @Id
    private String id;

    private String transactionId;
    private String type;          // DEPOSIT, WITHDRAW, TRANSFER
    private Double amount;
    private Date timestamp;
    private String status;

    private String sourceAccount;
    private String destinationAccount;
}
