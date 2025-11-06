package com.chrisgeek.jac.domain;

import static com.chrisgeek.jac.domain.MaintenanceUserTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.chrisgeek.jac.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class MaintenanceUserTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(MaintenanceUser.class);
        MaintenanceUser maintenanceUser1 = getMaintenanceUserSample1();
        MaintenanceUser maintenanceUser2 = new MaintenanceUser();
        assertThat(maintenanceUser1).isNotEqualTo(maintenanceUser2);

        maintenanceUser2.setId(maintenanceUser1.getId());
        assertThat(maintenanceUser1).isEqualTo(maintenanceUser2);

        maintenanceUser2 = getMaintenanceUserSample2();
        assertThat(maintenanceUser1).isNotEqualTo(maintenanceUser2);
    }
}
