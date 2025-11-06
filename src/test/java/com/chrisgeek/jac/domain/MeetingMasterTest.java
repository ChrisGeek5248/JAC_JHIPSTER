package com.chrisgeek.jac.domain;

import static com.chrisgeek.jac.domain.MeetingMasterTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.chrisgeek.jac.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class MeetingMasterTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(MeetingMaster.class);
        MeetingMaster meetingMaster1 = getMeetingMasterSample1();
        MeetingMaster meetingMaster2 = new MeetingMaster();
        assertThat(meetingMaster1).isNotEqualTo(meetingMaster2);

        meetingMaster2.setId(meetingMaster1.getId());
        assertThat(meetingMaster1).isEqualTo(meetingMaster2);

        meetingMaster2 = getMeetingMasterSample2();
        assertThat(meetingMaster1).isNotEqualTo(meetingMaster2);
    }
}
