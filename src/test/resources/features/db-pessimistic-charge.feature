Feature: DB pessimistic lock point charge concurrency control

  Scenario: 10 users concurrently charge and all succeed
    Given strategy is "DB_PESSIMISTIC"
    And user 3 starts with 0 points
    When 10 users concurrently charge 100 points
    Then the final balance should be 1000 points

    #DB 비관적 락 포인트 충전 동시성 제어