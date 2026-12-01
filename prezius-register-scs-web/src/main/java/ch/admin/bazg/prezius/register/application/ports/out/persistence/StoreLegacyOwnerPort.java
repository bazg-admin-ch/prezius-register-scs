package ch.admin.bazg.prezius.register.application.ports.out.persistence;

import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.LegacyOwner;

public interface StoreLegacyOwnerPort {

    LegacyOwner store(LegacyOwner legacyOwner);
}
