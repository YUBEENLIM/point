Feature: Redis distributed lock point charge concurrency control

  Scenario: 10 users concurrently charge and all succeed
    Given strategy is "REDIS_DISTRIBUTED"
    And user 5 starts with 0 points
    When 10 users concurrently charge 100 points
    Then the final balance should be 1000 points


    #Redis 분산 락 포인트 충전 동시성 제어