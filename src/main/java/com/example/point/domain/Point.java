package com.example.point.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

/**
 * 포인트 엔티티
 */
@Entity
@Table(name = "points")
public class Point {

    @Id
    private Long userId;

    private long balance;

    @Version
    private Long version; // 변경: 낙관적 락을 위해 version 필드 추가

    protected Point() {
    }

    public Point(Long userId, long balance) {
        this.userId = userId;
        this.balance = balance;
    }

    public Long getUserId() {
        return userId;
    }

    public long getBalance() {
        return balance;
    }

    public Long getVersion() {
        return version;
    }

    /**
     * 포인트 충전
     */
    public void charge(long amount) {
        this.balance += amount;
    }
}