package com.example.point.service;

import com.example.point.domain.Point;
import com.example.point.repository.PointRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

@Service
public class JavaNativePointService implements PointChargeService {

    private final PointRepository pointRepository;

    public JavaNativePointService(PointRepository pointRepository) {
        this.pointRepository = pointRepository;
    }

    @Override
    @Transactional
    public synchronized Point charge(Long userId, long amount) {
        try {
            Thread.sleep(200);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        pointRepository.incrementBalance(userId, amount);
        return pointRepository.findById(userId).orElseThrow();
    }

    @Override
    public String getStrategyName() {
        return "JAVA_NATIVE_SYNCHRONIZED";
    }
}
