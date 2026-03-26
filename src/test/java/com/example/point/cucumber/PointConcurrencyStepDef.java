package com.example.point.cucumber;

import com.example.point.domain.Point;
import com.example.point.repository.PointRepository;
import com.example.point.service.DbOptimisticPointService;
import com.example.point.service.DbPessimisticPointService;
import com.example.point.service.JavaExplicitPointService;
import com.example.point.service.JavaNativePointService;
import com.example.point.service.PointChargeService;
import com.example.point.service.RedisDistributedPointService;
import com.example.point.support.ConcurrencyTestSupport;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.springframework.beans.factory.annotation.Autowired;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class PointConcurrencyStepDef {

    @Autowired
    private PointRepository pointRepository;

    @Autowired
    private JavaNativePointService javaNativePointService;

    @Autowired
    private JavaExplicitPointService javaExplicitPointService;

    @Autowired
    private DbPessimisticPointService dbPessimisticPointService;

    @Autowired
    private DbOptimisticPointService dbOptimisticPointService;

    @Autowired
    private RedisDistributedPointService redisDistributedPointService;

    private PointChargeService selectedService;
    private Long userId;
    private long finalBalance;

    @Given("strategy is {string}")
    public void selectStrategy(String strategy) {
        switch (strategy) {
            case "JAVA_NATIVE" -> selectedService = javaNativePointService;
            case "JAVA_EXPLICIT" -> selectedService = javaExplicitPointService;
            case "DB_PESSIMISTIC" -> selectedService = dbPessimisticPointService;
            case "DB_OPTIMISTIC" -> selectedService = dbOptimisticPointService;
            case "REDIS_DISTRIBUTED" -> selectedService = redisDistributedPointService;
            default -> throw new IllegalArgumentException("Unsupported strategy: " + strategy);
        }
    }

    @Given("user {long} starts with {long} points")
    public void initPoint(Long userId, long amount) {
        this.userId = userId;
        pointRepository.deleteAll();
        pointRepository.save(new Point(userId, amount));
    }

    @When("{int} users concurrently charge {long} points")
    public void concurrentCharge(int threadCount, long amount) throws InterruptedException {
        ConcurrencyTestSupport.runConcurrently(threadCount, () -> selectedService.charge(userId, amount));
        finalBalance = pointRepository.findById(userId).orElseThrow().getBalance();
    }

    @Then("the final balance should be {long} points")
    public void assertBalance(long expected) {
        assertEquals(expected, finalBalance);
    }
}
