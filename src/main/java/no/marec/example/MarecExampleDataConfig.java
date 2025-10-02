package no.marec.example;

import no.marec.lsss.api.LsssAccess;
import no.marec.lsss.api.config.DataConfig;
import no.marec.lsss.api.util.parameters.BaseConfigParameter;
import no.marec.lsss.api.util.parameters.ConfigParameter;
import no.marec.lsss.api.util.parameters.ParameterFactory;
import no.marec.lsss.api.util.parameters.VoidConfigParameter;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

public final class MarecExampleDataConfig implements DataConfig {
    private final VoidConfigParameter timeSeriesHeader = ParameterFactory.header("Time series");

    public final ConfigParameter<Optional<Path>> timeSeriesDir;

    private final VoidConfigParameter geoJsonHeader = ParameterFactory.header("GeoJSON");

    public final ConfigParameter<Optional<Path>> geoJsonDataDir;

    private final VoidConfigParameter styleHeader = ParameterFactory.header("GeoJSON style");

    public final ConfigParameter<String> pointColor = ParameterFactory.stringParameter("pointColor", "Point color",
            "#000000", "Color of the form #rrggbb");
    public final ConfigParameter<Float> pointSize = ParameterFactory.floatParameter("pointSize", "Point size",
            5, "px", "");

    public final ConfigParameter<String> stroke = ParameterFactory.stringParameter("stroke", "Stroke color",
            "#000000", "Color of the form #rrggbb");
    public final ConfigParameter<Float> strokeWidth = ParameterFactory.floatParameter("strokeWidth", "Stroke width",
            2, "px", "");
    public final ConfigParameter<Float> strokeOpacity = ParameterFactory.floatParameter("strokeOpacity", "Stroke opacity",
            1, "", "");

    public final ConfigParameter<String> fill = ParameterFactory.stringParameter("fill", "Fill color",
            "#000000", "Color of the form #rrggbb");
    public final ConfigParameter<Float> fillOpacity = ParameterFactory.floatParameter("fillOpacity", "Fill opacity",
            0.6f, "", "");

    private final VoidConfigParameter echogramJsonHeader = ParameterFactory.header("EchogramJSON");

    public final ConfigParameter<Optional<Path>> echogramJsonDataDir;

    MarecExampleDataConfig(LsssAccess lsssAccess) {
        timeSeriesDir = ParameterFactory.surveyDirectoryParameter(lsssAccess, "TimeSeriesDir", "TimeSeries");
        geoJsonDataDir = ParameterFactory.surveyDirectoryParameter(lsssAccess, "GeoJsonDir", "GeoJSON");
        echogramJsonDataDir = ParameterFactory.surveyDirectoryParameter(lsssAccess, "EchogramJsonDir", "EchogramJSON");
    }

    @Override
    public String getId() {
        return "MarecExample.DataConfig";
    }

    @Override
    public String getLabel() {
        return "MAREC example data files";
    }

    @Override
    public String getDescription() {
        return "MAREC example data files";
    }

    @Override
    public List<? extends BaseConfigParameter<?>> getParameters() {
        return List.of(
                timeSeriesHeader,
                timeSeriesDir,

                geoJsonHeader,
                geoJsonDataDir,

                echogramJsonHeader,
                echogramJsonDataDir,

                styleHeader,

                pointColor,
                pointSize,

                ParameterFactory.spaceSeparator(),
                stroke,
                strokeWidth,
                strokeOpacity,

                ParameterFactory.spaceSeparator(),
                fill,
                fillOpacity
        );
    }

    public List<? extends BaseConfigParameter<?>> getStyleParameters() {
        return List.of(
                pointColor,
                pointSize,

                stroke,
                strokeWidth,
                strokeOpacity,

                fill,
                fillOpacity
        );
    }
}
