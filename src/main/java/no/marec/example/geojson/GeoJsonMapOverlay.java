package no.marec.example.geojson;

import no.marec.example.MarecExampleDataConfig;
import no.marec.lsss.api.modules.LsssOverlayDisplayData;
import no.marec.lsss.api.modules.MapOverlay;
import no.marec.lsss.api.modules.MapOverlayAccess;
import no.marec.lsss.api.util.observing.SubscriptionRegistry;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.function.Consumer;

public final class GeoJsonMapOverlay implements MapOverlay {
    private final MapOverlayAccess overlayAccess;
    private final MarecExampleDataConfig config;
    private final GeoJsonLoader loader;

    public GeoJsonMapOverlay(MapOverlayAccess overlayAccess, MarecExampleDataConfig config, GeoJsonLoader loader) {
        this.overlayAccess = overlayAccess;
        this.config = config;
        this.loader = loader;
    }

    @Override
    public void onEnable(SubscriptionRegistry registry) {
        Consumer<Object> recompute = overlayAccess.coalescingInModuleThread(__ -> overlayAccess.recompute());
        registry.add(recompute, List.of(
                overlayAccess.mapArea(),
                loader.data
        ));
        registry.add(recompute, config.getStyleParameters());
    }

    @Override
    public @Nullable LsssOverlayDisplayData computeDisplayData() {
        GeoJsonDisplayDataBuilder builder = new GeoJsonDisplayDataBuilder(overlayAccess.geoTransform()::geoToPix,
                overlayAccess.getBounds(), config);
        loader.data.getValue().forEach(builder::renderGeoJson);
        return builder.createDisplayData();
    }
}
