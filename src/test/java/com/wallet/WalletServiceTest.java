package com.wallet;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class WalletServiceTest {
    @Autowired WalletService service;

    @Test
    void repeatedTransferChargesOnceAndOverspendFails() {
        service.register("asha", "password123");
        service.register("ravi", "password123");
        service.deposit("asha", new BigDecimal("100"));

        service.transfer("asha", "ravi", new BigDecimal("40"), "k1");
        service.transfer("asha", "ravi", new BigDecimal("40"), "k1");
        assertEquals(0, service.balance("asha").compareTo(new BigDecimal("60")));

        assertThrows(RuntimeException.class,
                () -> service.transfer("asha", "ravi", new BigDecimal("500"), "k2"));
        assertEquals(0, service.balance("ravi").compareTo(new BigDecimal("40")));
    }
}
