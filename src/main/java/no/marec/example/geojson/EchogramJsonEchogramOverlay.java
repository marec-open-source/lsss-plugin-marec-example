package no.marec.example.geojson;

import no.marec.example.MarecExampleDataConfig;
import no.marec.lsss.api.modules.EchogramOverlay;
import no.marec.lsss.api.modules.EchogramOverlayAccess;
import no.marec.lsss.api.modules.LsssOverlayDisplayData;
import no.marec.lsss.api.util.observing.SubscriptionRegistry;
import org.geotools.geometry.Position2D;
import org.jspecify.annotations.Nullable;

import java.time.Instant;
import java.util.List;
import java.util.function.Consumer;

public final class EchogramJsonEchogramOverlay implements EchogramOverlay {
    private final EchogramOverlayAccess overlayAccess;
    private final MarecExampleDataConfig config;
    private final GeoJsonLoader loader;

    public EchogramJsonEchogramOverlay(EchogramOverlayAccess overlayAccess, MarecExampleDataConfig config, GeoJsonLoader loader) {
        this.overlayAccess = overlayAccess;
        this.config = config;
        this.loader = loader;
    }

    @Override
    public void onEnable(SubscriptionRegistry registry) {
        Consumer<Object> recompute = overlayAccess.coalescingInModuleThread(__ -> overlayAccess.recompute());
        registry.add(recompute, List.of(
                overlayAccess.echogramArea(),
                loader.data
        ));
        registry.add(recompute, config.getStyleParameters());
    }

    @Override
    public @Nullable LsssOverlayDisplayData computeDisplayData() {
        GeoJsonDisplayDataBuilder builder = new GeoJsonDisplayDataBuilder(this::toPixPos,
                overlayAccess.getBounds(), config);
        loader.data.getValue().forEach(builder::renderGeoJson);
        return builder.createDisplayData();
    }

    private Position2D toPixPos(double seconds, double depth) {
        long epochSecond = (long) seconds;
        int nanoAdjustment = (int) ((seconds - epochSecond) * 1e9);
        Instant instant = Instant.ofEpochSecond(epochSecond, nanoAdjustment);
        return new Position2D(
                overlayAccess.echogramPingTransform().instantToX(instant),
                overlayAccess.echogramDepthTransform().depthToY(depth, instant)
        );
    }
}
