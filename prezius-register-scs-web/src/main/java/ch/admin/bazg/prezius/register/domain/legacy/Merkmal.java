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
public class Merkmal extends LegacyEntity<Long> {

    @Id
    @Column(name = "SEQNR")
    private long seqNr;

    @Column(name = "BEZEICH_D")
    private String bezeichD;

    @Column(name = "BEZEICH_E")
    private String bezeichE;

    @Column(name = "BEZEICH_F")
    private String bezeichF;

    @Column(name = "BEZEICH_I")
    private String bezeichI;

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