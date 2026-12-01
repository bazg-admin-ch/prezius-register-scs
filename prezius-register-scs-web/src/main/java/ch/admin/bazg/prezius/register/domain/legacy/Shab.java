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
public class Shab extends LegacyEntity<Long> {

    @Id
    @Column(name = "SEQNR")
    private long seqNr;

    @Column(name = "PUBLART")
    private String publArt;

    @Column(name = "SHAB_DAT")
    private LocalDate shabDat;

    @Column(name = "ERNEUDAT")
    private LocalDate erneuDat;

    @Column(name = "GUELTAB")
    private LocalDate gueltAb;

    @Column(name = "INH_SEQNR")
    private Long inhSeqNr;

    @Column(name = "ZEI_SEQNR")
    private Long zeiSeqNr;

    @Column(name = "ZEI_TYP")
    private Integer zeiTyp;

    @Column(name = "BEW_SEQNR")
    private Long bewSeqNr;

    @Column(name = "ZUK_KM_NR ")
    private Long zukKmNr;

    @Column(name = "BEW_TYP")
    private Integer bewTyp;

    @Column(name = "DM")
    private LocalDate dm;

    @Override
    public Long getId() {
        return seqNr;
    }
}