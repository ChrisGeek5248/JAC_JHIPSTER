package com.chrisgeek.jac.domain;

import java.io.Serializable;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

/**
 * A Attendance.
 */
@Table("attendance")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class Attendance implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @Column("id")
    private Long id;

    @Column("is_new")
    private Boolean isNew;

    @Transient
    private Member member;

    @Transient
    private MeetingMaster meetingMaster;

    @Column("member_id")
    private Long memberId;

    @Column("meeting_master_id")
    private Long meetingMasterId;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public Attendance id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Boolean getIsNew() {
        return this.isNew;
    }

    public Attendance isNew(Boolean isNew) {
        this.setIsNew(isNew);
        return this;
    }

    public void setIsNew(Boolean isNew) {
        this.isNew = isNew;
    }

    public Member getMember() {
        return this.member;
    }

    public void setMember(Member member) {
        this.member = member;
        this.memberId = member != null ? member.getId() : null;
    }

    public Attendance member(Member member) {
        this.setMember(member);
        return this;
    }

    public MeetingMaster getMeetingMaster() {
        return this.meetingMaster;
    }

    public void setMeetingMaster(MeetingMaster meetingMaster) {
        this.meetingMaster = meetingMaster;
        this.meetingMasterId = meetingMaster != null ? meetingMaster.getId() : null;
    }

    public Attendance meetingMaster(MeetingMaster meetingMaster) {
        this.setMeetingMaster(meetingMaster);
        return this;
    }

    public Long getMemberId() {
        return this.memberId;
    }

    public void setMemberId(Long member) {
        this.memberId = member;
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
        if (!(o instanceof Attendance)) {
            return false;
        }
        return getId() != null && getId().equals(((Attendance) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "Attendance{" +
            "id=" + getId() +
            ", isNew='" + getIsNew() + "'" +
            "}";
    }
}
