package com.chrisgeek.jac.domain;

import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.LocalDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

/**
 * A Alma.
 */
@Table("alma")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class Alma implements Serializable {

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

    @Column("description")
    private String description;

    @Column("foto")
    private byte[] foto;

    @Column("foto_content_type")
    private String fotoContentType;

    @Column("blobformat")
    private String blobformat;

    @Column("datebirth")
    private LocalDate datebirth;

    @Column("social")
    private String social;

    @Column("document")
    private String document;

    @Column("ocupation")
    private String ocupation;

    @Column("member_since")
    private LocalDate memberSince;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public Alma id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return this.name;
    }

    public Alma name(String name) {
        this.setName(name);
        return this;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return this.email;
    }

    public Alma email(String email) {
        this.setEmail(email);
        return this;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return this.phone;
    }

    public Alma phone(String phone) {
        this.setPhone(phone);
        return this;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getDepartment() {
        return this.department;
    }

    public Alma department(String department) {
        this.setDepartment(department);
        return this;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getMunicipality() {
        return this.municipality;
    }

    public Alma municipality(String municipality) {
        this.setMunicipality(municipality);
        return this;
    }

    public void setMunicipality(String municipality) {
        this.municipality = municipality;
    }

    public String getColony() {
        return this.colony;
    }

    public Alma colony(String colony) {
        this.setColony(colony);
        return this;
    }

    public void setColony(String colony) {
        this.colony = colony;
    }

    public String getDescription() {
        return this.description;
    }

    public Alma description(String description) {
        this.setDescription(description);
        return this;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public byte[] getFoto() {
        return this.foto;
    }

    public Alma foto(byte[] foto) {
        this.setFoto(foto);
        return this;
    }

    public void setFoto(byte[] foto) {
        this.foto = foto;
    }

    public String getFotoContentType() {
        return this.fotoContentType;
    }

    public Alma fotoContentType(String fotoContentType) {
        this.fotoContentType = fotoContentType;
        return this;
    }

    public void setFotoContentType(String fotoContentType) {
        this.fotoContentType = fotoContentType;
    }

    public String getBlobformat() {
        return this.blobformat;
    }

    public Alma blobformat(String blobformat) {
        this.setBlobformat(blobformat);
        return this;
    }

    public void setBlobformat(String blobformat) {
        this.blobformat = blobformat;
    }

    public LocalDate getDatebirth() {
        return this.datebirth;
    }

    public Alma datebirth(LocalDate datebirth) {
        this.setDatebirth(datebirth);
        return this;
    }

    public void setDatebirth(LocalDate datebirth) {
        this.datebirth = datebirth;
    }

    public String getSocial() {
        return this.social;
    }

    public Alma social(String social) {
        this.setSocial(social);
        return this;
    }

    public void setSocial(String social) {
        this.social = social;
    }

    public String getDocument() {
        return this.document;
    }

    public Alma document(String document) {
        this.setDocument(document);
        return this;
    }

    public void setDocument(String document) {
        this.document = document;
    }

    public String getOcupation() {
        return this.ocupation;
    }

    public Alma ocupation(String ocupation) {
        this.setOcupation(ocupation);
        return this;
    }

    public void setOcupation(String ocupation) {
        this.ocupation = ocupation;
    }

    public LocalDate getMemberSince() {
        return this.memberSince;
    }

    public Alma memberSince(LocalDate memberSince) {
        this.setMemberSince(memberSince);
        return this;
    }

    public void setMemberSince(LocalDate memberSince) {
        this.memberSince = memberSince;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Alma)) {
            return false;
        }
        return getId() != null && getId().equals(((Alma) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "Alma{" +
            "id=" + getId() +
            ", name='" + getName() + "'" +
            ", email='" + getEmail() + "'" +
            ", phone='" + getPhone() + "'" +
            ", department='" + getDepartment() + "'" +
            ", municipality='" + getMunicipality() + "'" +
            ", colony='" + getColony() + "'" +
            ", description='" + getDescription() + "'" +
            ", foto='" + getFoto() + "'" +
            ", fotoContentType='" + getFotoContentType() + "'" +
            ", blobformat='" + getBlobformat() + "'" +
            ", datebirth='" + getDatebirth() + "'" +
            ", social='" + getSocial() + "'" +
            ", document='" + getDocument() + "'" +
            ", ocupation='" + getOcupation() + "'" +
            ", memberSince='" + getMemberSince() + "'" +
            "}";
    }
}
