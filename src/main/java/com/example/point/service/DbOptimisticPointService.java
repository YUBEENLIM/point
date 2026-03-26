package com.example.point.service;

import com.example.point.domain.Point;
import jakarta.persistence.OptimisticLockException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;

@Service
public class DbOptimisticPointService implements PointChargeService {

    private final PointRetryService pointRetryService;

    public DbOptimisticPointService(PointRetryService pointRetryService) {
        this.pointRetryService = pointRetryService;
    }

    @Override
    public Point charge(Long userId, long amount) {
        int maxRetry = 20;

        for (int attempt = 1; attempt <= maxRetry; attempt++) {
            try {
                return pointRetryService.chargeOnce(userId, amount);
            } catch (ObjectOptimisticLockingFailureException | OptimisticLockException e) {
                if (attempt == maxRetry) {
                    throw e;
                }

                try {
                    Thread.sleep(25L * attempt);
                } catch (InterruptedException interruptedException) {
                    Thread.currentThread().interrupt();
                    throw new RuntimeException(interruptedException);
                }
            }
        }

        throw new IllegalStateException("Retry loop ended unexpectedly");
    }

    @Override
    public String getStrategyName() {
        return "DB_OPTIMISTIC_LOCK";
    }
}
