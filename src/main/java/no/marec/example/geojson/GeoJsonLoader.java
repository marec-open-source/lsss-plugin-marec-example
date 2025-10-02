package no.marec.example.geojson;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.json.JsonMapper;
import no.marec.lsss.api.LsssAccess;
import no.marec.lsss.api.util.ObjectFactory;
import no.marec.lsss.api.util.observing.ObservableProperty;
import no.marec.lsss.api.util.parameters.ConfigParameter;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Stream;

public final class GeoJsonLoader {
    private final ConfigParameter<Optional<Path>> dataDir;
    private final LsssAccess lsssAccess;
    final ObservableProperty<List<GeoJson>> data = ObjectFactory.observableProperty(List.of());

    public GeoJsonLoader(ConfigParameter<Optional<Path>> dataDir, LsssAccess lsssAccess) {
        this.dataDir = dataDir;
        this.lsssAccess = lsssAccess;
        Consumer<Object> subscriber = ObjectFactory.coalescingObserver(lsssAccess, () -> {
            data.setValue(loadData());
        });
        dataDir.subscribe(subscriber);
        lsssAccess.reloadData().subscribe(subscriber);
    }

    private List<GeoJson> loadData() {
        Path dir = dataDir.getValue().orElse(null);
        if (dir == null || !Files.exists(dir)) {
            return List.of();
        }
        AtomicReference<List<GeoJson>> result = new AtomicReference<>(List.of());
        lsssAccess.runCancellableTask("Loading GeoJson files from " + dir, asyncHandle -> {
            JsonMapper jsonMapper = JsonMapper.builder()
                    .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
                    .build();
            try (Stream<Path> fileStream = Files.list(dir)) {
                List<GeoJson> geoJsons =  fileStream
                        .filter(file -> file.getFileName().toString().endsWith("json"))
                        .sorted()
                        .map(file -> {
                            try {
                                return jsonMapper.readValue(file.toFile(), GeoJson.class);
                            } catch (IOException e) {
                                Logger.getGlobal().log(Level.WARNING, "Error reading GeoJSON file " + file, e);
                                return null;
                            }
                        })
                        .filter(Objects::nonNull)
                        .toList();
                result.set(geoJsons);
            } catch (IOException e) {
                Logger.getGlobal().log(Level.WARNING, "Error listing files in directory " + dir, e);
            }
        });
        return result.get();
    }
}
