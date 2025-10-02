package no.marec.example.echogramplot;

import no.marec.lsss.api.data.Ping;
import no.marec.lsss.api.data.PingIndex;
import no.marec.lsss.api.modules.EchogramPlotFunctionEvaluation;
import no.marec.lsss.api.util.GeoPoint;
import org.geotools.nature.SunRelativePosition;

import java.util.Date;

public final class SunElevationFunction implements EchogramPlotFunctionEvaluation {
    public SunElevationFunction() {
    }

    @Override
    public double evaluate(Ping ping, int channel) {
        PingIndex pingIndex = ping.getPingIndex();
        GeoPoint geoPos = pingIndex.getGeographicalPosition();
        if (geoPos == null) {
            return Double.NaN;
        }
        SunRelativePosition sunRelativePosition = new SunRelativePosition();
        sunRelativePosition.setCoordinate(geoPos.getLongitude(), geoPos.getLongitude());
        sunRelativePosition.setDate(Date.from(pingIndex.getInstant()));
        return sunRelativePosition.getElevation();
    }
}
