package gpa.io;

import gpa.model.GradeScale;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Loads a grade scale from a small JSON file (no external library needed):
 * <pre>
 * { "name": "5.0 Scale", "max": 5.0,
 *   "grades": { "A": 5.0, "B": 4.0 },
 *   "excluded": ["W", "I"] }
 * </pre>
 */
public final class ScaleLoader {
    private static final Pattern NAME = Pattern.compile("\"name\"\\s*:\\s*\"([^\"]*)\"");
    private static final Pattern MAX = Pattern.compile("\"max\"\\s*:\\s*(-?\\d+(?:\\.\\d+)?)");
    private static final Pattern GRADES_BLOCK = Pattern.compile("\"grades\"\\s*:\\s*\\{([^}]*)\\}", Pattern.DOTALL);
    private static final Pattern EXCLUDED_BLOCK = Pattern.compile("\"excluded\"\\s*:\\s*\\[([^\\]]*)\\]", Pattern.DOTALL);
    private static final Pattern PAIR = Pattern.compile("\"([^\"]+)\"\\s*:\\s*(-?\\d+(?:\\.\\d+)?)");
    private static final Pattern STRING = Pattern.compile("\"([^\"]+)\"");

    private ScaleLoader() {
    }

    public static GradeScale load(Path file) throws IOException {
        return parse(Files.readString(file));
    }

    public static GradeScale parse(String json) {
        Matcher gm = GRADES_BLOCK.matcher(json);
        if (!gm.find()) {
            throw new IllegalArgumentException("Scale JSON is missing a \"grades\" object.");
        }
        Map<String, Double> grades = new LinkedHashMap<>();
        Matcher pm = PAIR.matcher(gm.group(1));
        while (pm.find()) {
            grades.put(pm.group(1), Double.parseDouble(pm.group(2)));
        }
        if (grades.isEmpty()) {
            throw new IllegalArgumentException("Scale JSON \"grades\" object is empty.");
        }

        Set<String> excluded = new LinkedHashSet<>();
        Matcher em = EXCLUDED_BLOCK.matcher(json);
        if (em.find()) {
            Matcher sm = STRING.matcher(em.group(1));
            while (sm.find()) {
                excluded.add(sm.group(1));
            }
        }

        Matcher nm = NAME.matcher(json);
        String name = nm.find() ? nm.group(1) : "Custom Scale";

        Matcher mm = MAX.matcher(json);
        double max = mm.find()
                ? Double.parseDouble(mm.group(1))
                : grades.values().stream().mapToDouble(Double::doubleValue).max().orElse(0);

        return new GradeScale(name, max, grades, excluded);
    }
}
