package gpa.io;

import gpa.model.Course;
import gpa.model.GradeScale;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Reads course results from CSV with columns: semester,code,title,units,grade.
 * A header row is optional. Bad rows are skipped and reported, never silently dropped.
 */
public final class CsvReader {

    /** Courses that were accepted plus a human-readable error for each rejected row. */
    public static final class ReadResult {
        private final List<Course> courses;
        private final List<String> errors;

        public ReadResult(List<Course> courses, List<String> errors) {
            this.courses = courses;
            this.errors = errors;
        }

        public List<Course> courses() { return courses; }

        public List<String> errors() { return errors; }

        public boolean hasErrors() {
            return !errors.isEmpty();
        }
    }

    private CsvReader() {
    }

    public static ReadResult read(Path file, GradeScale scale) throws IOException {
        return parse(Files.readAllLines(file), scale);
    }

    public static ReadResult parse(List<String> lines, GradeScale scale) {
        List<Course> courses = new ArrayList<>();
        List<String> errors = new ArrayList<>();

        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            int lineNo = i + 1;
            if (line.isBlank() || line.trim().startsWith("#")) {
                continue;
            }
            List<String> f = splitLine(line);
            if (f.get(0).trim().equalsIgnoreCase("semester")) {
                continue; // header row
            }
            if (f.size() < 5) {
                errors.add("Line " + lineNo + ": expected 5 columns (semester,code,title,units,grade) but found " + f.size());
                continue;
            }

            String semester = f.get(0).trim();
            String code = f.get(1).trim().toUpperCase();
            String title = f.get(2).trim();
            String unitsRaw = f.get(3).trim();
            String grade = f.get(4).trim().toUpperCase();

            if (semester.isEmpty() || code.isEmpty()) {
                errors.add("Line " + lineNo + ": semester and course code are required");
                continue;
            }
            if (unitsRaw.isEmpty()) {
                errors.add("Line " + lineNo + " (" + code + "): missing credit units");
                continue;
            }
            double units;
            try {
                units = Double.parseDouble(unitsRaw);
            } catch (NumberFormatException e) {
                errors.add("Line " + lineNo + " (" + code + "): units '" + unitsRaw + "' is not a number");
                continue;
            }
            if (units <= 0) {
                errors.add("Line " + lineNo + " (" + code + "): units must be greater than 0 (got " + unitsRaw + ")");
                continue;
            }
            if (!scale.isValid(grade)) {
                errors.add("Line " + lineNo + " (" + code + "): invalid grade symbol '" + f.get(4).trim() + "'");
                continue;
            }
            courses.add(new Course(semester, code, title, units, grade));
        }
        return new ReadResult(courses, errors);
    }

    /** Splits one CSV line, honouring double-quoted fields (so titles may contain commas). */
    static List<String> splitLine(String line) {
        List<String> out = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (inQuotes) {
                if (c == '"') {
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"') {
                        cur.append('"');
                        i++;
                    } else {
                        inQuotes = false;
                    }
                } else {
                    cur.append(c);
                }
            } else if (c == '"') {
                inQuotes = true;
            } else if (c == ',') {
                out.add(cur.toString());
                cur.setLength(0);
            } else {
                cur.append(c);
            }
        }
        out.add(cur.toString());
        return out;
    }
}
