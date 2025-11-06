package com.chrisgeek.jac.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class AlmaAttendanceTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    public static AlmaAttendance getAlmaAttendanceSample1() {
        return new AlmaAttendance().id(1L).permiso("permiso1").privilegio("privilegio1");
    }

    public static AlmaAttendance getAlmaAttendanceSample2() {
        return new AlmaAttendance().id(2L).permiso("permiso2").privilegio("privilegio2");
    }

    public static AlmaAttendance getAlmaAttendanceRandomSampleGenerator() {
        return new AlmaAttendance()
            .id(longCount.incrementAndGet())
            .permiso(UUID.randomUUID().toString())
            .privilegio(UUID.randomUUID().toString());
    }
}
