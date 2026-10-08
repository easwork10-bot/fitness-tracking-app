package support;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import model.TrackPoint;
public final class SyntheticData {
    private SyntheticData() { }
    public static Path path() throws Exception {
        return Paths.get(SyntheticData.class.getResource("/synthetic-trackpoints.csv").toURI());
    }
    public static List<String> rows() throws Exception {
        List<String> lines = Files.readAllLines(path(), StandardCharsets.UTF_8);
        return new ArrayList<>(lines.subList(1, lines.size()));
    }
    public static List<TrackPoint> points() throws Exception {
        List<TrackPoint> result = new ArrayList<>();
        for (String row : rows()) result.add(new TrackPoint(row));
        return result;
    }
}
