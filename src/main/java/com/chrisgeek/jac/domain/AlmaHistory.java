package com.chrisgeek.jac.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.LocalDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

/**
 * A AlmaHistory.
 */
@Table("alma_history")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class AlmaHistory implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @Column("id")
    private Long id;

    @NotNull(message = "must not be null")
    @Column("fecha")
    private LocalDate fecha;

    @NotNull(message = "must not be null")
    @Column("fechafin")
    private LocalDate fechafin;

    @Column("sector")
    private Integer sector;

    @Column("codigocelupaz")
    private String codigocelupaz;

    @Transient
    private Alma alma;

    @Transient
    @JsonIgnoreProperties(value = { "cellType" }, allowSetters = true)
    private Cell cell;

    @Transient
    private Privilege privilege;

    @Column("alma_id")
    private Long almaId;

    @Column("cell_id")
    private Long cellId;

    @Column("privilege_id")
    private Long privilegeId;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public AlmaHistory id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDate getFecha() {
        return this.fecha;
    }

    public AlmaHistory fecha(LocalDate fecha) {
        this.setFecha(fecha);
        return this;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public LocalDate getFechafin() {
        return this.fechafin;
    }

    public AlmaHistory fechafin(LocalDate fechafin) {
        this.setFechafin(fechafin);
        return this;
    }

    public void setFechafin(LocalDate fechafin) {
        this.fechafin = fechafin;
    }

    public Integer getSector() {
        return this.sector;
    }

    public AlmaHistory sector(Integer sector) {
        this.setSector(sector);
        return this;
    }

    public void setSector(Integer sector) {
        this.sector = sector;
    }

    public String getCodigocelupaz() {
        return this.codigocelupaz;
    }

    public AlmaHistory codigocelupaz(String codigocelupaz) {
        this.setCodigocelupaz(codigocelupaz);
        return this;
    }

    public void setCodigocelupaz(String codigocelupaz) {
        this.codigocelupaz = codigocelupaz;
    }

    public Alma getAlma() {
        return this.alma;
    }

    public void setAlma(Alma alma) {
        this.alma = alma;
        this.almaId = alma != null ? alma.getId() : null;
    }

    public AlmaHistory alma(Alma alma) {
        this.setAlma(alma);
        return this;
    }

    public Cell getCell() {
        return this.cell;
    }

    public void setCell(Cell cell) {
        this.cell = cell;
        this.cellId = cell != null ? cell.getId() : null;
    }

    public AlmaHistory cell(Cell cell) {
        this.setCell(cell);
        return this;
    }

    public Privilege getPrivilege() {
        return this.privilege;
    }

    public void setPrivilege(Privilege privilege) {
        this.privilege = privilege;
        this.privilegeId = privilege != null ? privilege.getId() : null;
    }

    public AlmaHistory privilege(Privilege privilege) {
        this.setPrivilege(privilege);
        return this;
    }

    public Long getAlmaId() {
        return this.almaId;
    }

    public void setAlmaId(Long alma) {
        this.almaId = alma;
    }

    public Long getCellId() {
        return this.cellId;
    }

    public void setCellId(Long cell) {
        this.cellId = cell;
    }

    public Long getPrivilegeId() {
        return this.privilegeId;
    }

    public void setPrivilegeId(Long privilege) {
        this.privilegeId = privilege;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof AlmaHistory)) {
            return false;
        }
        return getId() != null && getId().equals(((AlmaHistory) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "AlmaHistory{" +
            "id=" + getId() +
            ", fecha='" + getFecha() + "'" +
            ", fechafin='" + getFechafin() + "'" +
            ", sector=" + getSector() +
            ", codigocelupaz='" + getCodigocelupaz() + "'" +
            "}";
    }
}
