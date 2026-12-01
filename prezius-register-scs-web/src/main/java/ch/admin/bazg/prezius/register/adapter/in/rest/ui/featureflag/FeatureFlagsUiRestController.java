package ch.admin.bazg.prezius.register.adapter.in.rest.ui.featureflag;

import ch.admin.bazg.prezius.register.api.ui.api.FeatureFlagsApi;
import ch.admin.bazg.prezius.register.config.FeatureFlags;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import org.togglz.core.Feature;

import java.util.Arrays;
import java.util.Map;

import static java.util.stream.Collectors.toMap;

@RestController
@RequiredArgsConstructor
class FeatureFlagsUiRestController implements FeatureFlagsApi {

    @Override
    public ResponseEntity<Map<String, Boolean>> getFeatures() {
        final Map<String, Boolean> features = Arrays.stream(FeatureFlags.values())
                                                    .collect(toMap(FeatureFlags::name, Feature::isActive));
        return ResponseEntity.ok(features);
    }
}
