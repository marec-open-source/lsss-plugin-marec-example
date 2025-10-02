package no.marec.example.geojson;

import no.marec.example.MarecExampleDataConfig;
import no.marec.lsss.api.modules.LsssOverlayDisplayData;
import no.marec.lsss.api.util.LineStripBuilder;
import no.marec.lsss.api.util.ObjectFactory;
import org.jspecify.annotations.Nullable;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.Stroke;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

class GeoJsonDisplayDataBuilder {
    private final GeoToPixTransform geoToPixTransform;
    private final Rectangle bounds;
    private final MarecExampleDataConfig config;
    private final List<Drawable> drawables = new ArrayList<>();

    GeoJsonDisplayDataBuilder(GeoToPixTransform geoToPixTransform, Rectangle bounds, MarecExampleDataConfig config) {
        this.geoToPixTransform = geoToPixTransform;
        this.bounds = bounds;
        this.config = config;
    }

    @Nullable MyDisplayData createDisplayData() {
        return drawables.isEmpty() ? null : new MyDisplayData(drawables);
    }

    void renderGeoJson(GeoJson geoJson) {
        switch (geoJson) {
            case GeoJson.Geometry g -> renderGeometry(g, Map.of());
            case GeoJson.Feature f -> renderFeature(f);
            case GeoJson.FeatureCollection fc -> fc.features().forEach(this::renderFeature);
        }
    }

    private void renderFeature(GeoJson.Feature feature) {
        GeoJson.Geometry geometry = feature.geometry();
        if (geometry == null) {
            return;
        }
        Map<String, Object> properties = feature.properties();
        renderGeometry(geometry, properties != null ? properties : Map.of());
    }

    private void renderGeometry(GeoJson.Geometry geometry, Map<String, Object> properties) {
        List<Point2D> points = new ArrayList<>();

        Path2D.Float linesPath = new Path2D.Float();
        LineStripBuilder linesBuilder = ObjectFactory.lineStripBuilder(linesPath, bounds);

        Path2D.Float polygonsPath = new Path2D.Float();
        LineStripBuilder polygonsBuilder = ObjectFactory.lineStripBuilder(polygonsPath, bounds);

        addGeometry(geometry, points, linesBuilder, polygonsBuilder);

        if (!points.isEmpty()) {
            String pointColor = properties.get("point-color") instanceof String value
                    ? value
                    : config.pointColor.getValue();
            float pointSize = properties.get("point-size") instanceof Number value
                    ? value.floatValue()
                    : config.pointSize.getValue();
            Color color = toColor(pointColor, 1);
            Ellipse2D.Float circle = new Ellipse2D.Float();
            drawables.add(g -> {
                g.setColor(color);
                for (Point2D point : points) {
                    circle.setFrame((float) point.getX() - pointSize / 2, (float) point.getY() - pointSize / 2, pointSize, pointSize);
                    g.fill(circle);
                }
            });
        }
        if (!linesBuilder.isEmpty()) {
            String strokeColor = properties.get("stroke") instanceof String value
                    ? value
                    : config.stroke.getValue();
            float strokeOpacity = properties.get("stroke-opacity") instanceof Number value
                    ? value.floatValue()
                    : config.strokeOpacity.getValue();
            float strokeWidth = properties.get("stroke-width") instanceof Number value
                    ? value.floatValue()
                    : config.strokeWidth.getValue();
            Color color = toColor(strokeColor, strokeOpacity);
            Stroke stroke = new BasicStroke(strokeWidth);
            drawables.add(g -> {
                g.setColor(color);
                g.setStroke(stroke);
                g.draw(linesPath);
            });
        }
        if (!polygonsBuilder.isEmpty()) {
            String fillColor = properties.get("fill") instanceof String value
                    ? value
                    : config.fill.getValue();
            float fillOpacity = properties.get("fill-opacity") instanceof Number value
                    ? value.floatValue()
                    : config.fillOpacity.getValue();
            Color color = toColor(fillColor, fillOpacity);
            drawables.add(g -> {
                g.setColor(color);
                g.fill(polygonsPath);
            });
        }
    }

    private static Color toColor(String color, float opacity) {
        int rgb;
        try {
            rgb = Integer.decode(color);
        } catch (NumberFormatException ignore) {
            rgb = 0;
        }
        rgb |= Math.clamp(Math.round(opacity * 255), 0, 255) << 24;
        return new Color(rgb, true);
    }

    private void addGeometry(GeoJson.Geometry geometry, List<Point2D> points, LineStripBuilder lines, LineStripBuilder polygons) {
        switch (geometry) {
            case GeoJson.Point p -> addPoint(p.coordinates(), points);
            case GeoJson.MultiPoint mp -> {
                for (double[] coordinate : mp.coordinates()) {
                    addPoint(coordinate, points);
                }
            }
            case GeoJson.LineString ls -> addPath(ls.coordinates(), lines);
            case GeoJson.MultiLineString mls -> {
                for (double[][] coordinates : mls.coordinates()) {
                    addPath(coordinates, lines);
                }
            }
            case GeoJson.Polygon p -> addPath(p.coordinates(), polygons);
            case GeoJson.MultiPolygon mp -> {
                for (double[][] coordinates : mp.coordinates()) {
                    addPath(coordinates, polygons);
                }
            }
            case GeoJson.GeometryCollection gc -> {
                for (GeoJson.Geometry g : gc.geometries()) {
                    addGeometry(g, points, lines, polygons);
                }
            }
        }
    }

    private void addPoint(double[] coordinates, List<Point2D> points) {
        Point2D pix = geoToPixTransform.geoToPix(coordinates[0], coordinates[1]);
        if (bounds.contains(pix)) {
            points.add(pix);
        }
    }

    private void addPath(double[][] coordinates, LineStripBuilder builder) {
        for (double[] c : coordinates) {
            Point2D pix = geoToPixTransform.geoToPix(c[0], c[1]);
            builder.addPoint(pix.getX(), pix.getY());
        }
        builder.endLineStrip();
    }

    @FunctionalInterface
    interface GeoToPixTransform {
        Point2D geoToPix(double geoX, double geoY);
    }

    @FunctionalInterface
    private interface Drawable {
        void draw(Graphics2D g);
    }

    private record MyDisplayData(List<Drawable> drawables) implements LsssOverlayDisplayData {
        @Override
        public void draw(Graphics2D g) {
            drawables.forEach(drawable -> drawable.draw(g));
        }
    }
}
