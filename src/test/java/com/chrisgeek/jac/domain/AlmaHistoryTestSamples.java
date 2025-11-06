package com.chrisgeek.jac.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class AlmaHistoryTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));
    private static final AtomicInteger intCount = new AtomicInteger(random.nextInt() + (2 * Short.MAX_VALUE));

    public static AlmaHistory getAlmaHistorySample1() {
        return new AlmaHistory().id(1L).sector(1).codigocelupaz("codigocelupaz1");
    }

    public static AlmaHistory getAlmaHistorySample2() {
        return new AlmaHistory().id(2L).sector(2).codigocelupaz("codigocelupaz2");
    }

    public static AlmaHistory getAlmaHistoryRandomSampleGenerator() {
        return new AlmaHistory()
            .id(longCount.incrementAndGet())
            .sector(intCount.incrementAndGet())
            .codigocelupaz(UUID.randomUUID().toString());
    }
}
