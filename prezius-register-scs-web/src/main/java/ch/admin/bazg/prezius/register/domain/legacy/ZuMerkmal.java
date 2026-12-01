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

@Entity
@IdClass(ZuMerkmalCompositeKey.class)
@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PROTECTED) // For JPA
@Getter
@Builder(toBuilder = true)
public class ZuMerkmal extends LegacyEntity<ZuMerkmalCompositeKey> {

    @Id
    @Column(name = "MRK_SEQNR")
    private long mrkSeqNr;

    @Id
    @Column(name = "ZEI_SEQNR")
    private long zeiSeqNr;

    @Id
    @Column(name = "ZEI_TYP")
    private int zeiTyp;

    @Column(name = "DC")
    private LocalDate dc;

    @Override
    public LocalDate getDm() {
        return dc;
    }

    @Override
    public LocalDate getModifiedAt() {
        return getDc();
    }

    @Override
    public ZuMerkmalCompositeKey getId() {
        return new ZuMerkmalCompositeKey(mrkSeqNr, zeiSeqNr, zeiTyp);
    }


}