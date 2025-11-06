package com.chrisgeek.jac.domain;

import java.io.Serializable;
import java.time.LocalDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

/**
 * A Cell.
 */
@Table("cell")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class Cell implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @Column("id")
    private Long id;

    @Column("start_date")
    private LocalDate startDate;

    @Column("description")
    private String description;

    @Transient
    private CellType cellType;

    @Column("cell_type_id")
    private Long cellTypeId;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public Cell id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDate getStartDate() {
        return this.startDate;
    }

    public Cell startDate(LocalDate startDate) {
        this.setStartDate(startDate);
        return this;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public String getDescription() {
        return this.description;
    }

    public Cell description(String description) {
        this.setDescription(description);
        return this;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public CellType getCellType() {
        return this.cellType;
    }

    public void setCellType(CellType cellType) {
        this.cellType = cellType;
        this.cellTypeId = cellType != null ? cellType.getId() : null;
    }

    public Cell cellType(CellType cellType) {
        this.setCellType(cellType);
        return this;
    }

    public Long getCellTypeId() {
        return this.cellTypeId;
    }

    public void setCellTypeId(Long cellType) {
        this.cellTypeId = cellType;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Cell)) {
            return false;
        }
        return getId() != null && getId().equals(((Cell) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "Cell{" +
            "id=" + getId() +
            ", startDate='" + getStartDate() + "'" +
            ", description='" + getDescription() + "'" +
            "}";
    }
}
