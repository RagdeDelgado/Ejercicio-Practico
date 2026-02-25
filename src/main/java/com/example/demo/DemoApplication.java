package com.example.demo;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.List;

@SpringBootApplication
public class DemoApplication {
    public static void main(String[] args) {
        SpringApplication.run(DemoApplication.class, args);
    }

    @Bean
    CommandLineRunner run() {
        return args -> {

            // Lista de transacciones de ejemplo
            List<TransactionDTO> transactions = List.of(
                    new TransactionDTO("1", 100.0, "DEPOSIT"),
                    new TransactionDTO("2", -50.0, "WITHDRAWAL"),
                    new TransactionDTO("3", 200.0, "WITHDRAWAL"),
                    new TransactionDTO("4", -30.0, "WITHDRAWAL"),
                    new TransactionDTO("5", 500.0, "DEPOSIT")
            );

            Mono<Double> totalMono =
                    Flux.fromIterable(transactions)
                            .filter(tx -> "WITHDRAWAL"
                                    .equalsIgnoreCase(tx.getType()))
                            // 2
                            .map(tx -> new TransactionDTO(
                                    tx.getId(),
                                    Math.abs(tx.getAmount()),
                                    tx.getType()
                            ))
                            // 3
                            .delayElements(Duration.ofMillis(200))
                            // 5
                            .doOnNext(tx ->
                                    System.out.println("Procesada: " + tx))
                            // 4
                            .map(TransactionDTO::getAmount)
                            .reduce(0.0, Double::sum);

            // 5
            totalMono.subscribe(total ->
                    System.out.println("Total acumulado final: " + total)
            );

            //Thread.sleep(3000);
        };
    }
}
