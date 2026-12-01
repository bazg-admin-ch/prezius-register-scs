package ch.admin.bazg.prezius.register.application.ports.out.persistence;

import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkFrame;

public interface StoreMarkFramePort {

    MarkFrame store(MarkFrame markFrame);
}
