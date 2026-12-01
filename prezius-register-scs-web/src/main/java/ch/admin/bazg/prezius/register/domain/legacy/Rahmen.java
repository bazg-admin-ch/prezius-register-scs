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
public class Rahmen extends LegacyEntity<Long> {

    @Id
    @Column(name = "SEQNR")
    private long seqNr;

    @Column(name = "BESCHREIB_D")
    private String beschreibD;

    @Column(name = "BESCHREIB_E")
    private String beschreibE;

    @Column(name = "BESCHREIB_F")
    private String beschreibF;

    @Column(name = "BESCHREIB_I")
    private String beschreibI;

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