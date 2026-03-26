package com.example.point.repository;

import com.example.point.domain.Point;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface PointRepository extends JpaRepository<Point, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Point p where p.userId = :userId")
    Optional<Point> findByIdWithPessimisticLock(Long userId);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("update Point p set p.balance = p.balance + :amount where p.userId = :userId")
    int incrementBalance(@Param("userId") Long userId, @Param("amount") long amount);
}
