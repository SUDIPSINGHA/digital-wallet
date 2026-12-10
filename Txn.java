package com.wallet;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"sender", "idempotencyKey"}))
public class Txn {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String sender;
    private String receiver;
    @Column(precision = 19, scale = 2)
    private BigDecimal amount;
    private String idempotencyKey;
    private Instant createdAt = Instant.now();

    protected Txn() {}
    public Txn(String sender, String receiver, BigDecimal amount, String key) {
        this.sender = sender;
        this.receiver = receiver;
        this.amount = amount;
        this.idempotencyKey = key;
    }
    public Long getId() { return id; }
    public String getSender() { return sender; }
    public String getReceiver() { return receiver; }
    public BigDecimal getAmount() { return amount; }
    public Instant getCreatedAt() { return createdAt; }
}
