package com.chrisgeek.jac.domain;

import jakarta.validation.constraints.*;
import java.io.Serializable;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

/**
 * A MaintenanceUser.
 */
@Table("maintenance_user")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class MaintenanceUser implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @Column("id")
    private Long id;

    @NotNull(message = "must not be null")
    @Column("login")
    private String login;

    @NotNull(message = "must not be null")
    @Column("codigocelupaz")
    private String codigocelupaz;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public MaintenanceUser id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getLogin() {
        return this.login;
    }

    public MaintenanceUser login(String login) {
        this.setLogin(login);
        return this;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    public String getCodigocelupaz() {
        return this.codigocelupaz;
    }

    public MaintenanceUser codigocelupaz(String codigocelupaz) {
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
        if (!(o instanceof MaintenanceUser)) {
            return false;
        }
        return getId() != null && getId().equals(((MaintenanceUser) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "MaintenanceUser{" +
            "id=" + getId() +
            ", login='" + getLogin() + "'" +
            ", codigocelupaz='" + getCodigocelupaz() + "'" +
            "}";
    }
}
