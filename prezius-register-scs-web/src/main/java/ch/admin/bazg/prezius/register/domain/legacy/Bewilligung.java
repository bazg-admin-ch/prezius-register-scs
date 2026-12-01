package ch.admin.bazg.prezius.register.domain.legacy;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Entity
@IdClass(BewilligungCompositeKey.class)
@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PROTECTED) // For JPA
@Getter
@Builder(toBuilder = true)
public class Bewilligung extends LegacyEntity<BewilligungCompositeKey> implements Registrierung {

    public static final List<Integer> BEWILLIGUNG_TYP_WHITE_LIST = List.of(2, 3, 5, 6, 7);

    @Id
    @Column(name = "SEQNR")
    private long seqNr;
    @Id
    @Column(name = "TYP")
    private int typ;

    @Column(name = "INH_SEQNR")
    private long inhSeqNr;

    @Column(name = "EINGANG")
    private LocalDate eingang;

    @Column(name = "EINTRAG")
    private LocalDate eintrag;

    @Column(name = "GUELTAB")
    private LocalDate gueltAb;

    @Column(name = "ERNEUDAT")
    private LocalDate erneuDat;

    @Column(name = "VERFALL")
    private LocalDate verfall;

    @Column(name = "GELOESCHT")
    private LocalDate geloescht;

    @Column(name = "BEMERKUNG")
    private String bemerkung;

    @Column(name = "DC")
    private LocalDate dc;

    @Column(name = "DM")
    private LocalDate dm;

    @Override
    public BewilligungCompositeKey getId() {
        return new BewilligungCompositeKey(seqNr, typ);
    }
}