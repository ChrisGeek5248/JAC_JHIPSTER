package com.chrisgeek.jac.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.io.Serializable;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

/**
 * A AlmaAttendance.
 */
@Table("alma_attendance")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class AlmaAttendance implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @Column("id")
    private Long id;

    @Column("permiso")
    private String permiso;

    @Column("asistio")
    private Boolean asistio;

    @Column("privilegio")
    private String privilegio;

    @Transient
    @JsonIgnoreProperties(value = { "alma", "cell", "privilege" }, allowSetters = true)
    private AlmaHistory almaHistory;

    @Transient
    private MeetingMaster meetingMaster;

    @Column("alma_history_id")
    private Long almaHistoryId;

    @Column("meeting_master_id")
    private Long meetingMasterId;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public AlmaAttendance id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getPermiso() {
        return this.permiso;
    }

    public AlmaAttendance permiso(String permiso) {
        this.setPermiso(permiso);
        return this;
    }

    public void setPermiso(String permiso) {
        this.permiso = permiso;
    }

    public Boolean getAsistio() {
        return this.asistio;
    }

    public AlmaAttendance asistio(Boolean asistio) {
        this.setAsistio(asistio);
        return this;
    }

    public void setAsistio(Boolean asistio) {
        this.asistio = asistio;
    }

    public String getPrivilegio() {
        return this.privilegio;
    }

    public AlmaAttendance privilegio(String privilegio) {
        this.setPrivilegio(privilegio);
        return this;
    }

    public void setPrivilegio(String privilegio) {
        this.privilegio = privilegio;
    }

    public AlmaHistory getAlmaHistory() {
        return this.almaHistory;
    }

    public void setAlmaHistory(AlmaHistory almaHistory) {
        this.almaHistory = almaHistory;
        this.almaHistoryId = almaHistory != null ? almaHistory.getId() : null;
    }

    public AlmaAttendance almaHistory(AlmaHistory almaHistory) {
        this.setAlmaHistory(almaHistory);
        return this;
    }

    public MeetingMaster getMeetingMaster() {
        return this.meetingMaster;
    }

    public void setMeetingMaster(MeetingMaster meetingMaster) {
        this.meetingMaster = meetingMaster;
        this.meetingMasterId = meetingMaster != null ? meetingMaster.getId() : null;
    }

    public AlmaAttendance meetingMaster(MeetingMaster meetingMaster) {
        this.setMeetingMaster(meetingMaster);
        return this;
    }

    public Long getAlmaHistoryId() {
        return this.almaHistoryId;
    }

    public void setAlmaHistoryId(Long almaHistory) {
        this.almaHistoryId = almaHistory;
    }

    public Long getMeetingMasterId() {
        return this.meetingMasterId;
    }

    public void setMeetingMasterId(Long meetingMaster) {
        this.meetingMasterId = meetingMaster;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof AlmaAttendance)) {
            return false;
        }
        return getId() != null && getId().equals(((AlmaAttendance) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "AlmaAttendance{" +
            "id=" + getId() +
            ", permiso='" + getPermiso() + "'" +
            ", asistio='" + getAsistio() + "'" +
            ", privilegio='" + getPrivilegio() + "'" +
            "}";
    }
}
