package com.wallet;

import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TxnRepository extends JpaRepository<Txn, Long> {
    Optional<Txn> findBySenderAndIdempotencyKey(String sender, String idempotencyKey);
    List<Txn> findBySenderOrReceiverOrderByIdDesc(String sender, String receiver);
}
