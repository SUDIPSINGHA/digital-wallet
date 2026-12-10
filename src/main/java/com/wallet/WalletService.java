package com.wallet;

import java.math.BigDecimal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class WalletService {
    private final AccountRepository accounts;
    private final TxnRepository txns;
    private final PasswordEncoder encoder;

    public WalletService(AccountRepository accounts, TxnRepository txns, PasswordEncoder encoder) {
        this.accounts = accounts;
        this.txns = txns;
        this.encoder = encoder;
    }

    @Transactional
    public void register(String username, String password) {
        if (accounts.findByUsername(username).isPresent())
            throw error(HttpStatus.CONFLICT, "Username already taken");
        accounts.save(new Account(username, encoder.encode(password)));
    }

    public BigDecimal balance(String username) {
        return accounts.findByUsername(username).orElseThrow().getBalance();
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public BigDecimal deposit(String username, BigDecimal amount) {
        Account account = lock(id(username));
        account.add(amount);
        txns.save(new Txn(null, username, amount, null));
        return account.getBalance();
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public Txn transfer(String from, String to, BigDecimal amount, String key) {
        Long fromId = id(from);
        Long toId = id(to);
        if (fromId.equals(toId)) throw error(HttpStatus.BAD_REQUEST, "Cannot send to yourself");

        // Lock in id order so two opposite transfers cannot deadlock
        Account first = lock(Math.min(fromId, toId));
        Account second = lock(Math.max(fromId, toId));
        Account sender = first.getId().equals(fromId) ? first : second;
        Account receiver = sender == first ? second : first;

        // Checked after locking, so a repeated request waits and then finds the first one
        Txn old = txns.findBySenderAndIdempotencyKey(from, key).orElse(null);
        if (old != null) {
            if (!old.getReceiver().equals(receiver.getUsername()) || old.getAmount().compareTo(amount) != 0)
                throw error(HttpStatus.CONFLICT, "Key already used for a different transfer");
            return old;
        }
        if (sender.getBalance().compareTo(amount) < 0)
            throw error(HttpStatus.BAD_REQUEST, "Insufficient balance");

        sender.add(amount.negate());
        receiver.add(amount);
        return txns.save(new Txn(from, receiver.getUsername(), amount, key));
    }

    public List<Txn> history(String username) {
        return txns.findBySenderOrReceiverOrderByIdDesc(username, username);
    }

    private Long id(String username) {
        return accounts.findIdByUsername(username)
                .orElseThrow(() -> error(HttpStatus.NOT_FOUND, "User not found"));
    }

    private Account lock(Long id) {
        return accounts.lockById(id).orElseThrow();
    }

    private ResponseStatusException error(HttpStatus status, String message) {
        return new ResponseStatusException(status, message);
    }
}
