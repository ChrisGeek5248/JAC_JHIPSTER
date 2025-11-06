package com.chrisgeek.jac.domain;

import static com.chrisgeek.jac.domain.AlmaHistoryTestSamples.*;
import static com.chrisgeek.jac.domain.AlmaTestSamples.*;
import static com.chrisgeek.jac.domain.CellTestSamples.*;
import static com.chrisgeek.jac.domain.PrivilegeTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.chrisgeek.jac.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class AlmaHistoryTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(AlmaHistory.class);
        AlmaHistory almaHistory1 = getAlmaHistorySample1();
        AlmaHistory almaHistory2 = new AlmaHistory();
        assertThat(almaHistory1).isNotEqualTo(almaHistory2);

        almaHistory2.setId(almaHistory1.getId());
        assertThat(almaHistory1).isEqualTo(almaHistory2);

        almaHistory2 = getAlmaHistorySample2();
        assertThat(almaHistory1).isNotEqualTo(almaHistory2);
    }

    @Test
    void almaTest() throws Exception {
        AlmaHistory almaHistory = getAlmaHistoryRandomSampleGenerator();
        Alma almaBack = getAlmaRandomSampleGenerator();

        almaHistory.setAlma(almaBack);
        assertThat(almaHistory.getAlma()).isEqualTo(almaBack);

        almaHistory.alma(null);
        assertThat(almaHistory.getAlma()).isNull();
    }

    @Test
    void cellTest() throws Exception {
        AlmaHistory almaHistory = getAlmaHistoryRandomSampleGenerator();
        Cell cellBack = getCellRandomSampleGenerator();

        almaHistory.setCell(cellBack);
        assertThat(almaHistory.getCell()).isEqualTo(cellBack);

        almaHistory.cell(null);
        assertThat(almaHistory.getCell()).isNull();
    }

    @Test
    void privilegeTest() throws Exception {
        AlmaHistory almaHistory = getAlmaHistoryRandomSampleGenerator();
        Privilege privilegeBack = getPrivilegeRandomSampleGenerator();

        almaHistory.setPrivilege(privilegeBack);
        assertThat(almaHistory.getPrivilege()).isEqualTo(privilegeBack);

        almaHistory.privilege(null);
        assertThat(almaHistory.getPrivilege()).isNull();
    }
}
