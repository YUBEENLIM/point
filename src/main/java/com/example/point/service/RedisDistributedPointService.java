package com.example.point.service;

import com.example.point.domain.Point;
import com.example.point.exception.LockFailedException;
import com.example.point.lock.FakeRedisLock;
import com.example.point.repository.PointRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

@Service
public class RedisDistributedPointService implements PointChargeService {

    private final PointRepository pointRepository;
    private final FakeRedisLock fakeRedisLock;

    public RedisDistributedPointService(PointRepository pointRepository, FakeRedisLock fakeRedisLock) {
        this.pointRepository = pointRepository;
        this.fakeRedisLock = fakeRedisLock;
    }

    @Override
    @Transactional
    public Point charge(Long userId, long amount) {
        String key = "point:lock:" + userId;
        boolean locked = false;
        int maxRetry = 100;

        for (int i = 0; i < maxRetry; i++) {
            if (fakeRedisLock.tryLock(key)) {
                locked = true;
                break;
            }

            try {
                Thread.sleep(50);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new RuntimeException(e);
            }
        }

        if (!locked) {
            throw new LockFailedException("Redis lock acquisition failed");
        }

        try {
            try {
                Thread.sleep(200);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }

            pointRepository.incrementBalance(userId, amount);
            return pointRepository.findById(userId).orElseThrow();
        } finally {
            fakeRedisLock.unlock(key);
        }
    }

    @Override
    public String getStrategyName() {
        return "REDIS_DISTRIBUTED_LOCK";
    }
}
