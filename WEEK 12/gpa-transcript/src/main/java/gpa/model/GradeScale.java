package gpa.model;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * A configurable grading scale, e.g. A=5, B=4 ... on a 5.0 system.
 * "Excluded" symbols (W, I, IP...) are valid but do not count toward GPA.
 */
public final class GradeScale {
    private final String name;
    private final double max;
    private final Map<String, Double> points;
    private final Set<String> excluded;

    public GradeScale(String name, double max, Map<String, Double> points, Set<String> excluded) {
        if (points == null || points.isEmpty()) {
            throw new IllegalArgumentException("Grade scale must define at least one grade.");
        }
        if (max <= 0) {
            throw new IllegalArgumentException("Scale maximum must be positive.");
        }
        this.name = name;
        this.max = max;
        this.points = new LinkedHashMap<>();
        points.forEach((k, v) -> this.points.put(k.trim().toUpperCase(), v));
        this.excluded = Set.copyOf(excluded.stream().map(s -> s.trim().toUpperCase()).collect(Collectors.toList()));
    }

    /** Standard 5.0 scale. */
    public static GradeScale defaultFivePoint() {
        Map<String, Double> p = new LinkedHashMap<>();
        p.put("A", 5.0);
        p.put("B", 4.0);
        p.put("C", 3.0);
        p.put("D", 2.0);
        p.put("E", 1.0);
        p.put("F", 0.0);
        return new GradeScale("5.0 Scale", 5.0, p, Set.of("W", "I", "IP"));
    }

    public String name() { return name; }

    public double max() { return max; }

    public Map<String, Double> points() { return Map.copyOf(points); }

    private static String norm(String g) {
        return g == null ? "" : g.trim().toUpperCase();
    }

    public boolean isExcluded(String grade) {
        return excluded.contains(norm(grade));
    }

    /** True if the symbol is on the scale or is an excluded symbol. */
    public boolean isValid(String grade) {
        String g = norm(grade);
        return points.containsKey(g) || excluded.contains(g);
    }

    public double pointsFor(String grade) {
        Double p = points.get(norm(grade));
        if (p == null) {
            throw new IllegalArgumentException("Unknown grade symbol: '" + grade + "'");
        }
        return p;
    }

    /** Lowest grade symbol whose points are at least {@code required}, or null if none. */
    public String lowestGradeAtLeast(double required) {
        String best = null;
        double bestPts = Double.MAX_VALUE;
        for (Map.Entry<String, Double> e : points.entrySet()) {
            if (e.getValue() >= required - 1e-9 && e.getValue() < bestPts) {
                best = e.getKey();
                bestPts = e.getValue();
            }
        }
        return best;
    }
}
