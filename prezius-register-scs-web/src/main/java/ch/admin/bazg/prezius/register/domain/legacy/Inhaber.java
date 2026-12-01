package ch.admin.bazg.prezius.register.domain.legacy;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PROTECTED) // For JPA
@Getter
@Builder(toBuilder = true)
public class Inhaber extends LegacyEntity<Long> {

    @Id
    @Column(name = "SEQNR")
    private long seqNr;

    @Column(name = "NAME")
    private String name;

    @Column(name = "ADRESS1")
    private String adress1;

    @Column(name = "ADRESS2")
    private String adress2;

    @Column(name = "ADRESS3")
    private String adress3;

    @Column(name = "PLZ_PLZ")
    private String plzPlz;

    @Column(name = "PLZ_ORT")
    private String plzOrt;

    @Column(name = "LAND")
    private String land;

    @Column(name = "TELEFON1")
    private String telefon1;

    @Column(name = "TELEFON2")
    private String telefon2;

    @Column(name = "INTTEL")
    private String intTel;

    @Column(name = "E_MAIL")
    private String eMail;

    @Column(name = "SPC")
    private String spc;

    @Column(name = "KONPERSON")
    private String konPerson;

    @Column(name = "GESCHART")
    private String geschart;

    @Column(name = "BEMERKUNG")
    private String bemerkung;

    @Column(name = "DC")
    private LocalDate dc;

    @Column(name = "DM")
    private LocalDate dm;

    @Override
    public Long getId() {
        return seqNr;
    }
}