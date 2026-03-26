package com.example.point.service;

import com.example.point.domain.Point;
import com.example.point.repository.PointRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

@Service
public class DbPessimisticPointService implements PointChargeService {

    private final PointRepository pointRepository;

    public DbPessimisticPointService(PointRepository pointRepository) {
        this.pointRepository = pointRepository;
    }

    @Override
    @Transactional
    public Point charge(Long userId, long amount) {
        pointRepository.findByIdWithPessimisticLock(userId).orElseThrow();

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
        return "DB_PESSIMISTIC_LOCK";
    }
}
