package ch.admin.bazg.prezius.register.domain.legacy;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;

import java.time.LocalDate;

@Entity
@IdClass(ZeichenCompositeKey.class)
@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PROTECTED) // For JPA
@Getter
@Builder(toBuilder = true)
public class Zeichen extends LegacyEntity<ZeichenCompositeKey> implements Registrierung {

    @Id
    @Column(name = "SEQNR")
    private long seqNr;

    @Column(name = "TYP")
    private int typ;

    @Column(name = "KM")
    private int kM;

    @Column(name = "INH_SEQNR")
    private long inhSeqNr;

    @Column(name = "BUKOMBI")
    private String buKombi;

    @Column(name = "ZAKOMBI")
    private String zaKombi;

    @Column(name = "ERHABEN")
    @Enumerated(EnumType.STRING)
    private ErhabenState erhaben;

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

    @Column(name = "BEW_SEQNR")
    private Long bewSeqNr;

    @Column(name = "BEW_TYP")
    private Integer bewTyp;

    @Column(name = "DC")
    private LocalDate dc;

    @Column(name = "DM")
    private LocalDate dm;

    @Override
    public ZeichenCompositeKey getId() {
        return new ZeichenCompositeKey(seqNr, typ);
    }

    public boolean isKm() {
        return kM == 1;
    }

    @Getter
    @RequiredArgsConstructor
    public enum ErhabenState {
        J(true),
        N(false);

        private final boolean isElevated;
    }
}