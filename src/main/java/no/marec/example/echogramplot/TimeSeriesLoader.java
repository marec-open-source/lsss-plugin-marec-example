package no.marec.example.echogramplot;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.json.JsonMapper;
import no.marec.example.MarecExampleDataConfig;
import no.marec.lsss.api.LsssAccess;
import no.marec.lsss.api.modules.EchogramPlotFunction;
import no.marec.lsss.api.util.ObjectFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public final class TimeSeriesLoader {
    private final MarecExampleDataConfig dataConfig;
    private final LsssAccess lsssAccess;
    private List<EchogramPlotFunction> echogramPlotFunctions = List.of();

    public TimeSeriesLoader(MarecExampleDataConfig dataConfig, LsssAccess lsssAccess) {
        this.dataConfig = dataConfig;
        this.lsssAccess = lsssAccess;
        Consumer<Object> subscriber = ObjectFactory.coalescingObserver(lsssAccess, this::update);
        dataConfig.timeSeriesDir.subscribe(subscriber);
        lsssAccess.reloadData().subscribe(subscriber);
    }

    private void update() {
        List<TimeSeries> timeSeriesList = loadData();
        Set<String> selected = echogramPlotFunctions.stream()
                .filter(f -> f.selected().getValue())
                .map(EchogramPlotFunction::getId)
                .collect(Collectors.toSet());
        echogramPlotFunctions.forEach(lsssAccess.echogramPlot()::removeFunction);
        echogramPlotFunctions = timeSeriesList.stream()
                .map(timeSeries -> {
                    TimeSeriesFunction f = new TimeSeriesFunction(timeSeries.points());
                    EchogramPlotFunction echogramPlotFunction = lsssAccess.echogramPlot().addFunction(
                            timeSeries.id(), timeSeries.label(), "",
                            timeSeries.unit(), false,
                            (ping, channel) -> f.eval(ping.getPingIndex().getInstant()));
                    echogramPlotFunction.selected().setValue(selected.contains(timeSeries.id()));
                    return echogramPlotFunction;
                })
                .toList();
    }

    private List<TimeSeries> loadData() {
        Path dir = dataConfig.timeSeriesDir.getValue().orElse(null);
        if (dir == null || !Files.exists(dir)) {
            return List.of();
        }
        AtomicReference<List<TimeSeries>> resultRef = new AtomicReference<>(List.of());
        lsssAccess.runCancellableTask("Loading time series files from " + dir, asyncHandle -> {
            JsonMapper jsonMapper = JsonMapper.builder()
                    .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
                    .build();
            try (Stream<Path> fileStream = Files.list(dir)) {
                List<TimeSeries> result = fileStream
                        .filter(file -> file.getFileName().toString().endsWith("json"))
                        .sorted()
                        .map(file -> {
                            try {
                                return jsonMapper.readValue(file.toFile(), TimeSeries.class);
                            } catch (Exception e) {
                                Logger.getGlobal().log(Level.WARNING, "Error reading time series file " + file, e);
                                return null;
                            }
                        })
                        .filter(Objects::nonNull)
                        .toList();
                resultRef.set(result);
            } catch (IOException e) {
                Logger.getGlobal().log(Level.WARNING, "Error listing files in directory " + dir, e);
            }
        });
        return resultRef.get();
    }
}
