package com.chrisgeek.jac.domain;

import static com.chrisgeek.jac.domain.AlmaAttendanceTestSamples.*;
import static com.chrisgeek.jac.domain.AlmaHistoryTestSamples.*;
import static com.chrisgeek.jac.domain.MeetingMasterTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.chrisgeek.jac.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class AlmaAttendanceTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(AlmaAttendance.class);
        AlmaAttendance almaAttendance1 = getAlmaAttendanceSample1();
        AlmaAttendance almaAttendance2 = new AlmaAttendance();
        assertThat(almaAttendance1).isNotEqualTo(almaAttendance2);

        almaAttendance2.setId(almaAttendance1.getId());
        assertThat(almaAttendance1).isEqualTo(almaAttendance2);

        almaAttendance2 = getAlmaAttendanceSample2();
        assertThat(almaAttendance1).isNotEqualTo(almaAttendance2);
    }

    @Test
    void almaHistoryTest() throws Exception {
        AlmaAttendance almaAttendance = getAlmaAttendanceRandomSampleGenerator();
        AlmaHistory almaHistoryBack = getAlmaHistoryRandomSampleGenerator();

        almaAttendance.setAlmaHistory(almaHistoryBack);
        assertThat(almaAttendance.getAlmaHistory()).isEqualTo(almaHistoryBack);

        almaAttendance.almaHistory(null);
        assertThat(almaAttendance.getAlmaHistory()).isNull();
    }

    @Test
    void meetingMasterTest() throws Exception {
        AlmaAttendance almaAttendance = getAlmaAttendanceRandomSampleGenerator();
        MeetingMaster meetingMasterBack = getMeetingMasterRandomSampleGenerator();

        almaAttendance.setMeetingMaster(meetingMasterBack);
        assertThat(almaAttendance.getMeetingMaster()).isEqualTo(meetingMasterBack);

        almaAttendance.meetingMaster(null);
        assertThat(almaAttendance.getMeetingMaster()).isNull();
    }
}
