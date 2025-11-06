package com.chrisgeek.jac.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class MaintenanceUserTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    public static MaintenanceUser getMaintenanceUserSample1() {
        return new MaintenanceUser().id(1L).login("login1").codigocelupaz("codigocelupaz1");
    }

    public static MaintenanceUser getMaintenanceUserSample2() {
        return new MaintenanceUser().id(2L).login("login2").codigocelupaz("codigocelupaz2");
    }

    public static MaintenanceUser getMaintenanceUserRandomSampleGenerator() {
        return new MaintenanceUser()
            .id(longCount.incrementAndGet())
            .login(UUID.randomUUID().toString())
            .codigocelupaz(UUID.randomUUID().toString());
    }
}
