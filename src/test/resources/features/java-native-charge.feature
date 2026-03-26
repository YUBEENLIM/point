Feature: Java Native synchronized point charge concurrency control

  Scenario: 10 users concurrently charge and all succeed
    Given strategy is "JAVA_NATIVE"
    And user 1 starts with 0 points
    When 10 users concurrently charge 100 points
    Then the final balance should be 1000 points

  #Java Native synchronized 포인트 충전 동시성 제어