package com.chrisgeek.jac.domain;

import static com.chrisgeek.jac.domain.UserPermissionTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.chrisgeek.jac.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class UserPermissionTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(UserPermission.class);
        UserPermission userPermission1 = getUserPermissionSample1();
        UserPermission userPermission2 = new UserPermission();
        assertThat(userPermission1).isNotEqualTo(userPermission2);

        userPermission2.setId(userPermission1.getId());
        assertThat(userPermission1).isEqualTo(userPermission2);

        userPermission2 = getUserPermissionSample2();
        assertThat(userPermission1).isNotEqualTo(userPermission2);
    }
}
