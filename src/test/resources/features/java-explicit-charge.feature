Feature: Java Explicit ReentrantLock point charge concurrency control

  Scenario: 10 users concurrently charge and all succeed
    Given strategy is "JAVA_EXPLICIT"
    And user 2 starts with 0 points
    When 10 users concurrently charge 100 points
    Then the final balance should be 1000 points

    #Java Explicit ReentrantLock 포인트 충전 동시성 제어