package no.marec.example.echogramplot;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;

final class TimeSeriesFunction {
    private final long[] times;
    private final double[] values;

    public TimeSeriesFunction(List<TimeSeries.Point> points) {
        int n = points.size();
        times = new long[n];
        values = new double[n];
        for (int i = 0; i < n; i++) {
            TimeSeries.Point point = points.get(i);
            times[i] = Instant.parse(point.time()).toEpochMilli();
            values[i] = point.value();
        }
    }

    double eval(Instant instant) {
        long t = instant.toEpochMilli();
        int i = Arrays.binarySearch(times, t);
        if (i >= 0) {
            // Exact match.
            return values[i];
        }
        int insertionPoint = -i - 1;
        if (insertionPoint <= 0 || insertionPoint >= times.length) {
            // Don't extrapolate.
            return Double.NaN;
        }
        // Interpolate.
        long t0 = times[insertionPoint - 1];
        long t1 = times[insertionPoint];
        double y0 = values[insertionPoint - 1];
        double y1 = values[insertionPoint];
        double a = (double) (t - t0) / (t1 - t0);
        return (1 - a) * y0 + a * y1;
    }
}
