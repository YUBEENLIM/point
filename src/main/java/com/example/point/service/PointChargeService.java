package com.example.point.service;

import com.example.point.domain.Point;

/**
 * 전략별 포인트 충전 서비스 공통 인터페이스
 */
public interface PointChargeService {

    /**
     * 포인트 충전
     */
    Point charge(Long userId, long amount);

    /**
     * 전략명 반환
     */
    String getStrategyName();
}