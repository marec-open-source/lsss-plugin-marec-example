package no.marec.example;

import no.marec.example.echogramplot.SunElevationFunction;
import no.marec.example.echogramplot.TimeSeriesLoader;
import no.marec.example.geojson.EchogramJsonEchogramOverlay;
import no.marec.example.geojson.GeoJsonLoader;
import no.marec.example.geojson.GeoJsonMapOverlay;
import no.marec.lsss.api.LsssAccess;
import no.marec.lsss.api.LsssPlugin;
import no.marec.lsss.api.config.DataConfig;
import no.marec.lsss.api.modules.ModuleRegistry;

import java.util.List;

final class MarecExamplePlugin implements LsssPlugin {
    private final LsssAccess lsssAccess;
    private final MarecExampleDataConfig config;
    private final GeoJsonLoader geoJsonLoader;
    private final GeoJsonLoader echogramJsonLoader;

    MarecExamplePlugin(LsssAccess lsssAccess) {
        config = new MarecExampleDataConfig(lsssAccess);
        new TimeSeriesLoader(config, lsssAccess);
        geoJsonLoader = new GeoJsonLoader(config.geoJsonDataDir, lsssAccess);
        echogramJsonLoader = new GeoJsonLoader(config.echogramJsonDataDir, lsssAccess);
        this.lsssAccess = lsssAccess;
    }

    @Override
    public String getHelpResourceDir() {
        return "no/marec/example/resources/help";
    }

    @Override
    public void addModules(ModuleRegistry moduleRegistry) {
        moduleRegistry.addEchogramOverlay(new ModuleRegistry.RelativePosition.Default(),
                "MarecExample.EchogramJsonEchogramOverlay", "EchogramJSON",
                "Displays contents of GeoJSON-like files",
                overlayAccess -> new EchogramJsonEchogramOverlay(overlayAccess, config, echogramJsonLoader));

        moduleRegistry.addMapOverlay(
                new ModuleRegistry.RelativePosition.Default(),
                "MarecExample.GeoJsonMapOverlay", "GeoJSON",
                "Displays contents of GeoJSON files",
                overlayAccess -> new GeoJsonMapOverlay(overlayAccess, config, geoJsonLoader));
    }

    @Override
    public void setup() {
        lsssAccess.echogramPlot().addFunction("MarecExample.SunElevation", "Sun elevation", "",
                "deg", false, new SunElevationFunction());
    }

    @Override
    public List<DataConfig> getDataConfigs() {
        return List.of(config);
    }
}
