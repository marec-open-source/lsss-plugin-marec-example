package no.marec.example.geojson;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Map;

@JsonTypeInfo(use = JsonTypeInfo.Id.SIMPLE_NAME, include = JsonTypeInfo.As.PROPERTY, property = "type")
@JsonSubTypes({
        @JsonSubTypes.Type(GeoJson.Point.class),
        @JsonSubTypes.Type(GeoJson.MultiPoint.class),
        @JsonSubTypes.Type(GeoJson.LineString.class),
        @JsonSubTypes.Type(GeoJson.MultiLineString.class),
        @JsonSubTypes.Type(GeoJson.Polygon.class),
        @JsonSubTypes.Type(GeoJson.MultiPolygon.class),
        @JsonSubTypes.Type(GeoJson.GeometryCollection.class),
        @JsonSubTypes.Type(GeoJson.Feature.class),
        @JsonSubTypes.Type(GeoJson.FeatureCollection.class),
})
public sealed interface GeoJson {

    sealed interface Geometry extends GeoJson {}

    record Point(double[] coordinates) implements Geometry {}

    record MultiPoint(double[][] coordinates) implements Geometry {}

    record LineString(double[][] coordinates) implements Geometry {}

    record MultiLineString(double[][][] coordinates) implements Geometry {}

    record Polygon(double[][] coordinates) implements Geometry {}

    record MultiPolygon(double[][][] coordinates) implements Geometry {}

    record GeometryCollection(Geometry[] geometries) implements Geometry {}

    record Feature(@Nullable Geometry geometry, @Nullable Map<String, Object> properties) implements GeoJson {}

    record FeatureCollection(List<Feature> features) implements GeoJson {}
}
