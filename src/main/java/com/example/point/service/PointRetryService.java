package com.example.point.service;

import com.example.point.domain.Point;
import com.example.point.repository.PointRepository;
import jakarta.persistence.OptimisticLockException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * 낙관적 락 재시도용 내부 서비스
 *
 * 주의:
 * 같은 클래스 안에서 @Transactional 재호출하면 프록시가 적용되지 않을 수 있어서
 * 재시도 대상 로직을 별도 빈으로 분리함
 */
@Service
public class PointRetryService {

    private final PointRepository pointRepository;

    public PointRetryService(PointRepository pointRepository) {
        this.pointRepository = pointRepository;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW) // 변경: 재시도마다 새로운 트랜잭션
    public Point chargeOnce(Long userId, long amount) {
        Point point = pointRepository.findById(userId).orElseThrow();

        long currentBalance = point.getBalance();

        try {
            Thread.sleep(200);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        point.charge(amount);
        return pointRepository.saveAndFlush(point); // 변경: 즉시 flush 하여 version 충돌 유도/검출
    }
}