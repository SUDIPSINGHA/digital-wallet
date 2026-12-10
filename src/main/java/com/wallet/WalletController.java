package com.wallet;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.security.Principal;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
public class WalletController {
    public record Register(@NotBlank @Pattern(regexp = "[a-z0-9_]{3,30}") String username,
                           @NotBlank @Size(min = 8, max = 60) String password) {}
    public record Deposit(@NotNull @DecimalMin("0.01") @Digits(integer = 10, fraction = 2) BigDecimal amount) {}
    public record Transfer(@NotBlank String to,
                           @NotNull @DecimalMin("0.01") @Digits(integer = 10, fraction = 2) BigDecimal amount) {}

    private final WalletService service;

    public WalletController(WalletService service) { this.service = service; }

    @PostMapping("/auth/register")
    @ResponseStatus(HttpStatus.CREATED)
    public void register(@Valid @RequestBody Register body) {
        service.register(body.username(), body.password());
    }

    @GetMapping("/wallet/balance")
    public Map<String, BigDecimal> balance(Principal user) {
        return Map.of("balance", service.balance(user.getName()));
    }

    @PostMapping("/wallet/deposit")
    public Map<String, BigDecimal> deposit(Principal user, @Valid @RequestBody Deposit body) {
        return Map.of("balance", service.deposit(user.getName(), body.amount()));
    }

    @PostMapping("/wallet/transfer")
    public Txn transfer(Principal user, @RequestHeader("Idempotency-Key") String key,
                        @Valid @RequestBody Transfer body) {
        return service.transfer(user.getName(), body.to(), body.amount(), key);
    }

    @GetMapping("/wallet/transactions")
    public List<Txn> history(Principal user) {
        return service.history(user.getName());
    }
}
