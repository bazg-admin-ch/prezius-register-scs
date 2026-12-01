package ch.admin.bazg.prezius.register.application.implementation.synchronizelegacydata;

import ch.admin.bazg.prezius.register.domain.legacy.LegacyEntity;
import ch.admin.bazg.prezius.register.domain.persisted.HasTimestamps;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@SuppressWarnings("java:S119")
public abstract class AbstractSynchronizationStep<LEGACY_ID, LEGACY_ENTITY extends LegacyEntity<LEGACY_ID>, PREZIUS_ENTITY extends HasTimestamps> {

    public abstract List<LEGACY_ENTITY> fetchLegacyEntities(List<LEGACY_ID> legacyIdList);
    public abstract Map<LEGACY_ID, PREZIUS_ENTITY> fetchPreziusEntitiesMap(List<LEGACY_ID> legacyIdList);
    public abstract void createNewPreziusEntity(LEGACY_ENTITY legacyEntity);
    public abstract void updatePreziusEntity(LEGACY_ENTITY legacyEntity, PREZIUS_ENTITY preziusEntity);

    @Transactional
    public void synchronizeBatch(final List<LEGACY_ID> legacyIdList) {
        final List<LEGACY_ID> immutableLegacyIdList = List.copyOf(legacyIdList);

        final Map<LEGACY_ID, PREZIUS_ENTITY> preziusEntities = this.fetchPreziusEntitiesMap(immutableLegacyIdList);
        this.fetchLegacyEntities(immutableLegacyIdList)
                .forEach(legacyEntity -> this.synchronizeSingleEntity(legacyEntity, preziusEntities));
    }

    private void synchronizeSingleEntity(final LEGACY_ENTITY legacyEntity, final Map<LEGACY_ID, PREZIUS_ENTITY> preziusEntityMap) {
        Optional.ofNullable(preziusEntityMap.get(legacyEntity.getId())).ifPresentOrElse(
                foundPreziusEntity -> this.updatePreziusEntityIfLegacyEntityIsNewer(legacyEntity, foundPreziusEntity),
                () -> this.createNewPreziusEntity(legacyEntity));
    }

    protected void updatePreziusEntityIfLegacyEntityIsNewer(final LEGACY_ENTITY legacyEntity, final PREZIUS_ENTITY preziusEntity) {
        final LocalDate preziusEntityModifiedOn = preziusEntity.getModifiedAt().toLocalDate();
        if (preziusEntityModifiedOn.isBefore(legacyEntity.getModifiedAt()) || preziusEntityModifiedOn.isEqual(legacyEntity.getModifiedAt())) {
            this.updatePreziusEntity(legacyEntity, preziusEntity);
        }
    }
}
