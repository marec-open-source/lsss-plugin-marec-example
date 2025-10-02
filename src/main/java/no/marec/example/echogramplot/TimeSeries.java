package no.marec.example.echogramplot;

import java.util.List;

public record TimeSeries(
        String id,
        String label,
        String unit,
        List<Point> points
) {
    public record Point(String time, double value) {}
}
