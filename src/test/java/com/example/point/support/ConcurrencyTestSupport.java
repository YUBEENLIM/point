package com.example.point.support;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

/**
 * 동시성 테스트 지원 유틸
 */
public final class ConcurrencyTestSupport {

    private ConcurrencyTestSupport() {
    }

    public static void runConcurrently(int threadCount, Runnable task) throws InterruptedException {
        ExecutorService executorService = Executors.newFixedThreadPool(threadCount);
        CountDownLatch readyLatch = new CountDownLatch(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(threadCount);

        List<Future<?>> futures = new ArrayList<>();

        for (int i = 0; i < threadCount; i++) {
            futures.add(executorService.submit(() -> {
                readyLatch.countDown();

                try {
                    startLatch.await();
                    task.run();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    doneLatch.countDown();
                }
            }));
        }

        // 모든 스레드 준비 대기
        readyLatch.await();

        // 동시에 시작
        startLatch.countDown();

        // 모든 작업 종료 대기
        doneLatch.await();

        executorService.shutdown();
        executorService.awaitTermination(5, TimeUnit.SECONDS);

        // 실행 중 예외 확인
        for (Future<?> future : futures) {
            try {
                future.get();
            } catch (ExecutionException e) {
                throw new RuntimeException("동시성 테스트 중 예외 발생", e.getCause());
            }
        }
    }
}