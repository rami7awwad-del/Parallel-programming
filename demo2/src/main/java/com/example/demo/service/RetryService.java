package com.example.demo.service;

import org.springframework.stereotype.Service;

@Service
public class RetryService {

    // =========================================
    // BEFORE RETRY
    // =========================================

    public String beforeRetry() {

        System.out.println("=== BEFORE RETRY ===");

        throw new RuntimeException("Server Failure");
    }

    // =========================================
    // AFTER RETRY
    // =========================================

    public String afterRetry() {

        System.out.println("=== AFTER RETRY ===");

        int maxAttempts = 3;

        for (int attempt = 1; attempt <= maxAttempts; attempt++) {

            try {

                System.out.println("Attempt: " + attempt);

                // simulate random failure
                if (attempt < 3) {
                    throw new RuntimeException("Temporary Failure");
                }

                return "Operation Success After Retry";

            } catch (Exception e) {

                System.out.println("Failure: " + e.getMessage());

                try {
                    Thread.sleep(1000);
                } catch (InterruptedException ex) {
                    ex.printStackTrace();
                }
            }
        }

        return "Operation Failed";
    }
}