# Digital Wallet API
Java 17, Spring Boot, Spring Security, JPA, MySQL. Money is simulated.

## Run
Start MySQL, set DB_USER and DB_PASSWORD, then:

    mvn test
    mvn spring-boot:run

## Try it
    curl -X POST localhost:8080/auth/register -H "Content-Type: application/json" -d '{"username":"asha","password":"password123"}'
    curl -X POST localhost:8080/auth/register -H "Content-Type: application/json" -d '{"username":"ravi","password":"password123"}'
    curl -u asha:password123 -X POST localhost:8080/wallet/deposit -H "Content-Type: application/json" -d '{"amount":500}'
    curl -u asha:password123 -X POST localhost:8080/wallet/transfer -H "Content-Type: application/json" -H "Idempotency-Key: t1" -d '{"to":"ravi","amount":100}'
    curl -u asha:password123 localhost:8080/wallet/balance
    curl -u asha:password123 localhost:8080/wallet/transactions
