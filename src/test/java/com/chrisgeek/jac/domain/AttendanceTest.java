package com.chrisgeek.jac.domain;

import static com.chrisgeek.jac.domain.AttendanceTestSamples.*;
import static com.chrisgeek.jac.domain.MeetingMasterTestSamples.*;
import static com.chrisgeek.jac.domain.MemberTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.chrisgeek.jac.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class AttendanceTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Attendance.class);
        Attendance attendance1 = getAttendanceSample1();
        Attendance attendance2 = new Attendance();
        assertThat(attendance1).isNotEqualTo(attendance2);

        attendance2.setId(attendance1.getId());
        assertThat(attendance1).isEqualTo(attendance2);

        attendance2 = getAttendanceSample2();
        assertThat(attendance1).isNotEqualTo(attendance2);
    }

    @Test
    void memberTest() throws Exception {
        Attendance attendance = getAttendanceRandomSampleGenerator();
        Member memberBack = getMemberRandomSampleGenerator();

        attendance.setMember(memberBack);
        assertThat(attendance.getMember()).isEqualTo(memberBack);

        attendance.member(null);
        assertThat(attendance.getMember()).isNull();
    }

    @Test
    void meetingMasterTest() throws Exception {
        Attendance attendance = getAttendanceRandomSampleGenerator();
        MeetingMaster meetingMasterBack = getMeetingMasterRandomSampleGenerator();

        attendance.setMeetingMaster(meetingMasterBack);
        assertThat(attendance.getMeetingMaster()).isEqualTo(meetingMasterBack);

        attendance.meetingMaster(null);
        assertThat(attendance.getMeetingMaster()).isNull();
    }
}
