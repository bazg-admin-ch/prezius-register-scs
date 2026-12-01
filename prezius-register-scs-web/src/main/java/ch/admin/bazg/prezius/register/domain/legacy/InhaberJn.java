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
import java.time.LocalDateTime;

@Entity
@IdClass(InhaberJnCompositeKey.class) // The table has no primary key, but JPA requires one, thus we use all fields to make one
@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PROTECTED) // For JPA
@Getter
@Builder(toBuilder = true)
public class InhaberJn extends LegacyEntity<InhaberJnCompositeKey> {

    @Id
    @Column(name = "JN_NOTES")
    private String jnNotes;

    @Id
    @Column(name = "JN_DATETIME")
    private LocalDateTime jnDateTime;

    @Id
    @Column(name = "SEQNR")
    private Long seqNr;

    @Override
    public InhaberJnCompositeKey getId() {
        return new InhaberJnCompositeKey(jnNotes, jnDateTime, seqNr);
    }

    @Override
    public LocalDate getDm() {
        return jnDateTime.toLocalDate();
    }
}