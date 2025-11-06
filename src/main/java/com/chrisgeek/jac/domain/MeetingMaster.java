package com.chrisgeek.jac.domain;

import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.LocalDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

/**
 * A MeetingMaster.
 */
@Table("meeting_master")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class MeetingMaster implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @Column("id")
    private Long id;

    @NotNull(message = "must not be null")
    @Column("datemeeting")
    private LocalDate datemeeting;

    @Column("ofrenda")
    private Double ofrenda;

    @Column("visitacor")
    private Boolean visitacor;

    @Column("visitatu")
    private Boolean visitatu;

    @Column("realizada")
    private Boolean realizada;

    @Column("note")
    private String note;

    @Column("doneby")
    private String doneby;

    @Column("foto")
    private byte[] foto;

    @Column("foto_content_type")
    private String fotoContentType;

    @Column("evento")
    private Boolean evento;

    @Column("tema")
    private String tema;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public MeetingMaster id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDate getDatemeeting() {
        return this.datemeeting;
    }

    public MeetingMaster datemeeting(LocalDate datemeeting) {
        this.setDatemeeting(datemeeting);
        return this;
    }

    public void setDatemeeting(LocalDate datemeeting) {
        this.datemeeting = datemeeting;
    }

    public Double getOfrenda() {
        return this.ofrenda;
    }

    public MeetingMaster ofrenda(Double ofrenda) {
        this.setOfrenda(ofrenda);
        return this;
    }

    public void setOfrenda(Double ofrenda) {
        this.ofrenda = ofrenda;
    }

    public Boolean getVisitacor() {
        return this.visitacor;
    }

    public MeetingMaster visitacor(Boolean visitacor) {
        this.setVisitacor(visitacor);
        return this;
    }

    public void setVisitacor(Boolean visitacor) {
        this.visitacor = visitacor;
    }

    public Boolean getVisitatu() {
        return this.visitatu;
    }

    public MeetingMaster visitatu(Boolean visitatu) {
        this.setVisitatu(visitatu);
        return this;
    }

    public void setVisitatu(Boolean visitatu) {
        this.visitatu = visitatu;
    }

    public Boolean getRealizada() {
        return this.realizada;
    }

    public MeetingMaster realizada(Boolean realizada) {
        this.setRealizada(realizada);
        return this;
    }

    public void setRealizada(Boolean realizada) {
        this.realizada = realizada;
    }

    public String getNote() {
        return this.note;
    }

    public MeetingMaster note(String note) {
        this.setNote(note);
        return this;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public String getDoneby() {
        return this.doneby;
    }

    public MeetingMaster doneby(String doneby) {
        this.setDoneby(doneby);
        return this;
    }

    public void setDoneby(String doneby) {
        this.doneby = doneby;
    }

    public byte[] getFoto() {
        return this.foto;
    }

    public MeetingMaster foto(byte[] foto) {
        this.setFoto(foto);
        return this;
    }

    public void setFoto(byte[] foto) {
        this.foto = foto;
    }

    public String getFotoContentType() {
        return this.fotoContentType;
    }

    public MeetingMaster fotoContentType(String fotoContentType) {
        this.fotoContentType = fotoContentType;
        return this;
    }

    public void setFotoContentType(String fotoContentType) {
        this.fotoContentType = fotoContentType;
    }

    public Boolean getEvento() {
        return this.evento;
    }

    public MeetingMaster evento(Boolean evento) {
        this.setEvento(evento);
        return this;
    }

    public void setEvento(Boolean evento) {
        this.evento = evento;
    }

    public String getTema() {
        return this.tema;
    }

    public MeetingMaster tema(String tema) {
        this.setTema(tema);
        return this;
    }

    public void setTema(String tema) {
        this.tema = tema;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof MeetingMaster)) {
            return false;
        }
        return getId() != null && getId().equals(((MeetingMaster) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "MeetingMaster{" +
            "id=" + getId() +
            ", datemeeting='" + getDatemeeting() + "'" +
            ", ofrenda=" + getOfrenda() +
            ", visitacor='" + getVisitacor() + "'" +
            ", visitatu='" + getVisitatu() + "'" +
            ", realizada='" + getRealizada() + "'" +
            ", note='" + getNote() + "'" +
            ", doneby='" + getDoneby() + "'" +
            ", foto='" + getFoto() + "'" +
            ", fotoContentType='" + getFotoContentType() + "'" +
            ", evento='" + getEvento() + "'" +
            ", tema='" + getTema() + "'" +
            "}";
    }
}
