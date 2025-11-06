package com.chrisgeek.jac.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class MeetingMasterTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    public static MeetingMaster getMeetingMasterSample1() {
        return new MeetingMaster().id(1L).note("note1").doneby("doneby1").tema("tema1");
    }

    public static MeetingMaster getMeetingMasterSample2() {
        return new MeetingMaster().id(2L).note("note2").doneby("doneby2").tema("tema2");
    }

    public static MeetingMaster getMeetingMasterRandomSampleGenerator() {
        return new MeetingMaster()
            .id(longCount.incrementAndGet())
            .note(UUID.randomUUID().toString())
            .doneby(UUID.randomUUID().toString())
            .tema(UUID.randomUUID().toString());
    }
}
