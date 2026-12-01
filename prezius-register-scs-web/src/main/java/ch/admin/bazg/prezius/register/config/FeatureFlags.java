package ch.admin.bazg.prezius.register.config;


import org.togglz.core.Feature;
import org.togglz.core.annotation.Label;

public enum FeatureFlags implements Feature {

    @Label("Test feature flag")
    PREZIUS_TEST_FEATURE_FLAG,

    @Label("Sync new licence types")
    MARSCHA_4388_SYNC_LICENCE_TYPES,

    @Label("Enables the new tab that only shows the registrations of the logged BP")
    DFEA_4162_INBOX_AND_PRESET_FILTER,

    @Label("Enables renewals and deletions, mark image management and mark management for registrations")
    PREZIUS_3_0,

    @Label("Disables automatic registration document generation")
    DFEA_3318_BEGLEITDOKUMENTE
}
