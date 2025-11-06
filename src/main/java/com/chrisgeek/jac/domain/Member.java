package com.chrisgeek.jac.domain;

import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.LocalDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

/**
 * A Member.
 */
@Table("member")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class Member implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @Column("id")
    private Long id;

    @NotNull(message = "must not be null")
    @Column("name")
    private String name;

    @Column("email")
    private String email;

    @Column("phone")
    private String phone;

    @Column("department")
    private String department;

    @Column("municipality")
    private String municipality;

    @Column("colony")
    private String colony;

    @Column("datebirth")
    private LocalDate datebirth;

    @Column("codigocelupaz")
    private String codigocelupaz;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public Member id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return this.name;
    }

    public Member name(String name) {
        this.setName(name);
        return this;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return this.email;
    }

    public Member email(String email) {
        this.setEmail(email);
        return this;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return this.phone;
    }

    public Member phone(String phone) {
        this.setPhone(phone);
        return this;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getDepartment() {
        return this.department;
    }

    public Member department(String department) {
        this.setDepartment(department);
        return this;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getMunicipality() {
        return this.municipality;
    }

    public Member municipality(String municipality) {
        this.setMunicipality(municipality);
        return this;
    }

    public void setMunicipality(String municipality) {
        this.municipality = municipality;
    }

    public String getColony() {
        return this.colony;
    }

    public Member colony(String colony) {
        this.setColony(colony);
        return this;
    }

    public void setColony(String colony) {
        this.colony = colony;
    }

    public LocalDate getDatebirth() {
        return this.datebirth;
    }

    public Member datebirth(LocalDate datebirth) {
        this.setDatebirth(datebirth);
        return this;
    }

    public void setDatebirth(LocalDate datebirth) {
        this.datebirth = datebirth;
    }

    public String getCodigocelupaz() {
        return this.codigocelupaz;
    }

    public Member codigocelupaz(String codigocelupaz) {
        this.setCodigocelupaz(codigocelupaz);
        return this;
    }

    public void setCodigocelupaz(String codigocelupaz) {
        this.codigocelupaz = codigocelupaz;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Member)) {
            return false;
        }
        return getId() != null && getId().equals(((Member) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "Member{" +
            "id=" + getId() +
            ", name='" + getName() + "'" +
            ", email='" + getEmail() + "'" +
            ", phone='" + getPhone() + "'" +
            ", department='" + getDepartment() + "'" +
            ", municipality='" + getMunicipality() + "'" +
            ", colony='" + getColony() + "'" +
            ", datebirth='" + getDatebirth() + "'" +
            ", codigocelupaz='" + getCodigocelupaz() + "'" +
            "}";
    }
}
