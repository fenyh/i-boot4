package com.i.boot.web.core.bandwidthLimit;

import java.util.concurrent.locks.LockSupport;

/**
 * 令牌桶算法实现
 * <p>
 * 核心原理：
 * 1. 桶容量：允许的突发流量上限
 * 2. 填充速率：长期平均传输速度
 * 3. 获取令牌：消耗对应数量的令牌，不足则等待
 */
public class TokenBucket {

    private final long capacity;              // 桶容量（字节）
    private final long initialRefillRate;     // 初始填充速率（字节/秒）
    private final long creationTime;
    private volatile long refillRate;         // 当前填充速率（字节/秒）
    private volatile long tokens;             // 当前令牌数（字节）
    private volatile long lastRefillTime;     // 上次填充时间（纳秒）
    // 统计信息
    private volatile long totalBytesConsumed;
    private volatile long totalWaitTimeNanos;

    public TokenBucket(long capacity, long refillRate) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("capacity must be positive");
        }
        if (refillRate <= 0) {
            throw new IllegalArgumentException("填充速率必须大于0");
        }
        this.capacity = capacity;
        this.initialRefillRate = refillRate;
        this.refillRate = refillRate;
        this.tokens = capacity;
        this.lastRefillTime = System.nanoTime();
        this.totalBytesConsumed = 0;
        this.totalWaitTimeNanos = 0;
        this.creationTime = System.nanoTime();
    }

    /**
     * 获取令牌（阻塞等待）
     * <p>
     * 注意：等待发生在锁外，不会阻塞其他线程并发地填充与消费令牌
     *
     * @param permits 需要的令牌数（字节数）
     */
    public void acquire(long permits) {
        if (permits <= 0) {
            return;
        }

        long waitTime;
        // 先在锁内尝试直接消费，不足时计算需等待的时间后在锁外睡眠
        synchronized (this) {
            refill();
            if (tokens >= permits) {
                tokens -= permits;
                totalBytesConsumed += permits;
                return;
            }
            waitTime = calculateWaitTime(permits);
        }

        sleepNanos(waitTime);
        totalWaitTimeNanos += waitTime;

        // 等待后重新竞争锁并消费（循环以应对并发竞争）
        while (true) {
            synchronized (this) {
                refill();
                if (tokens >= permits) {
                    tokens -= permits;
                    totalBytesConsumed += permits;
                    return;
                }
                waitTime = calculateWaitTime(permits);
            }
            sleepNanos(waitTime);
            totalWaitTimeNanos += waitTime;
        }
    }

    /**
     * 尝试获取令牌（非阻塞）
     *
     * @param permits 需要的令牌数
     * @return 是否成功获取
     */
    public synchronized boolean tryAcquire(long permits) {
        if (permits <= 0) {
            return true;
        }

        refill();

        if (tokens >= permits) {
            tokens -= permits;
            totalBytesConsumed += permits;
            return true;
        }

        return false;
    }

    /**
     * 计算令牌不足时需要等待的时间（纳秒），调用方需持有锁
     */
    private long calculateWaitTime(long permits) {
        long deficit = permits - tokens;
        return (deficit * 1_000_000_000L) / refillRate;
    }

    /**
     * 填充令牌（核心逻辑）
     */
    private void refill() {
        long now = System.nanoTime();
        long elapsedNanos = now - lastRefillTime;

        if (elapsedNanos <= 0) {
            return;
        }

        // 根据时间差计算补充的令牌数
        long newTokens = (elapsedNanos * refillRate) / 1_000_000_000L;

        if (newTokens > 0) {
            tokens = Math.min(capacity, tokens + newTokens);
            lastRefillTime = now;
        }
    }

    /**
     * 精确纳秒级等待
     */
    private void sleepNanos(long nanos) {
        if (nanos <= 0) {
            return;
        }

        long end = System.nanoTime() + nanos;
        while (System.nanoTime() < end) {
            LockSupport.parkNanos(Math.max(1000, end - System.nanoTime()));
        }
    }

    /**
     * 获取当前可用令牌数
     */
    public long getAvailableTokens() {
        refill();
        return tokens;
    }

    /**
     * 重置令牌桶
     */
    public synchronized void reset() {
        this.tokens = capacity;
        this.refillRate = initialRefillRate;
        this.lastRefillTime = System.nanoTime();
    }

    /**
     * 获取实际传输速率
     */
    public double getActualRate() {
        long elapsedNanos = System.nanoTime() - creationTime;
        if (elapsedNanos <= 0) {
            return 0;
        }
        long elapsedSeconds = elapsedNanos / 1_000_000_000L;
        return elapsedSeconds > 0 ? (double) totalBytesConsumed / elapsedSeconds : 0;
    }

    public long getCapacity() {
        return capacity;
    }

    public long getRefillRate() {
        return refillRate;
    }

    /**
     * 动态调整填充速率
     */
    public synchronized void setRefillRate(long newRate) {
        if (newRate <= 0) {
            throw new IllegalArgumentException("refillRate must be positive");
        }
        refill();
        this.refillRate = newRate;
    }

    public long getTotalBytesConsumed() {
        return totalBytesConsumed;
    }

    public long getTotalWaitTimeNanos() {
        return totalWaitTimeNanos;
    }

    public double getUtilization() {
        return capacity > 0 ? (double) tokens / capacity : 0;
    }
}
