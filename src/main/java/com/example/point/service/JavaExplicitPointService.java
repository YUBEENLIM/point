package com.example.point.service;

import com.example.point.domain.Point;
import com.example.point.repository.PointRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.concurrent.locks.ReentrantLock;

@Service
public class JavaExplicitPointService implements PointChargeService {

    private final PointRepository pointRepository;
    private final ReentrantLock lock = new ReentrantLock();

    public JavaExplicitPointService(PointRepository pointRepository) {
        this.pointRepository = pointRepository;
    }

    @Override
    @Transactional
    public Point charge(Long userId, long amount) {
        lock.lock();
        try {
            try {
                Thread.sleep(200);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }

            pointRepository.incrementBalance(userId, amount);
            return pointRepository.findById(userId).orElseThrow();
        } finally {
            lock.unlock();
        }
    }

    @Override
    public String getStrategyName() {
        return "JAVA_EXPLICIT_REENTRANT_LOCK";
    }
}
