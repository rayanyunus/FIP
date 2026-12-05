package gpa.io;

import gpa.model.Course;
import gpa.model.GradeScale;
import gpa.model.SemesterSummary;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

/** Builds and writes the plain-text transcript draft (header + per-semester sections + summary). */
public final class TranscriptWriter {
    private static final int WIDTH = 72;

    private TranscriptWriter() {
    }

    public static String render(String studentName, String studentId, String programme,
                                List<Course> courses, List<SemesterSummary> summaries,
                                GradeScale scale) {
        StringBuilder sb = new StringBuilder();
        String bar = "=".repeat(WIDTH);
        String thin = "-".repeat(WIDTH);

        sb.append(bar).append('\n');
        sb.append(center("ACADEMIC TRANSCRIPT (DRAFT)")).append('\n');
        sb.append(bar).append('\n');
        sb.append(String.format("Name       : %s%n", studentName));
        sb.append(String.format("Student ID : %s%n", studentId));
        sb.append(String.format("Programme  : %s%n", programme));
        sb.append(String.format(Locale.ROOT, "Grade scale: %s (max %.2f)%n", scale.name(), scale.max()));
        sb.append(String.format("Generated  : %s%n", LocalDate.now()));
        sb.append(bar).append("\n\n");

        for (SemesterSummary s : summaries) {
            sb.append(s.semester().toUpperCase()).append('\n');
            sb.append(thin).append('\n');
            sb.append(String.format("%-10s %-32s %5s %6s %8s%n", "CODE", "TITLE", "UNITS", "GRADE", "POINTS"));
            for (Course c : courses) {
                if (!c.semester().equals(s.semester())) {
                    continue;
                }
                String pts = scale.isExcluded(c.grade())
                        ? "n/a"
                        : String.format(Locale.ROOT, "%.2f", scale.pointsFor(c.grade()));
                sb.append(String.format(Locale.ROOT, "%-10s %-32s %5.1f %6s %8s%n",
                        c.code(), truncate(c.title(), 32), c.units(), c.grade(), pts));
            }
            sb.append(thin).append('\n');
            sb.append(String.format(Locale.ROOT, "Semester units: %.1f   GPA: %.2f%n", s.units(), s.gpa()));
            sb.append(String.format(Locale.ROOT, "Cumulative units: %.1f   CGPA: %.2f%n%n",
                    s.cumulativeUnits(), s.cgpa()));
        }

        sb.append(bar).append('\n');
        if (summaries.isEmpty()) {
            sb.append("No results recorded.\n");
        } else {
            SemesterSummary last = summaries.get(summaries.size() - 1);
            sb.append(String.format(Locale.ROOT, "FINAL CGPA: %.2f / %.2f   (total units: %.1f)%n",
                    last.cgpa(), scale.max(), last.cumulativeUnits()));
        }
        sb.append(bar).append('\n');
        sb.append("This is a draft for review and is not an official document.\n");
        return sb.toString();
    }

    public static void write(Path file, String content) throws IOException {
        Path parent = file.toAbsolutePath().getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        Files.writeString(file, content);
    }

    private static String center(String s) {
        int pad = Math.max(0, (WIDTH - s.length()) / 2);
        return " ".repeat(pad) + s;
    }

    private static String truncate(String s, int n) {
        return s.length() <= n ? s : s.substring(0, n - 1) + "~";
    }
}
