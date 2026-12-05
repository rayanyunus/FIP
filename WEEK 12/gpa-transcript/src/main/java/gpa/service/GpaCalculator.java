package gpa.service;

import gpa.model.Course;
import gpa.model.GradeScale;
import gpa.model.SemesterSummary;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Core grade math. Courses with excluded grades (W, I, ...) are ignored. */
public final class GpaCalculator {
    private final GradeScale scale;

    public GpaCalculator(GradeScale scale) {
        this.scale = scale;
    }

    /** Credit-weighted GPA over the given courses; 0.0 if no countable units. */
    public double gpa(List<Course> courses) {
        double units = countedUnits(courses);
        return units == 0 ? 0.0 : qualityPoints(courses) / units;
    }

    public double countedUnits(List<Course> courses) {
        return courses.stream()
                .filter(c -> !scale.isExcluded(c.grade()))
                .mapToDouble(Course::units)
                .sum();
    }

    public double qualityPoints(List<Course> courses) {
        return courses.stream()
                .filter(c -> !scale.isExcluded(c.grade()))
                .mapToDouble(c -> c.units() * scale.pointsFor(c.grade()))
                .sum();
    }

    /** One summary per semester, in order of first appearance, with running CGPA. */
    public List<SemesterSummary> summaries(List<Course> courses) {
        Map<String, List<Course>> bySemester = new LinkedHashMap<>();
        for (Course c : courses) {
            bySemester.computeIfAbsent(c.semester(), k -> new ArrayList<>()).add(c);
        }

        List<SemesterSummary> out = new ArrayList<>();
        double cumUnits = 0;
        double cumPoints = 0;
        for (Map.Entry<String, List<Course>> e : bySemester.entrySet()) {
            double units = countedUnits(e.getValue());
            double points = qualityPoints(e.getValue());
            cumUnits += units;
            cumPoints += points;
            out.add(new SemesterSummary(
                    e.getKey(),
                    units,
                    points,
                    units == 0 ? 0.0 : points / units,
                    cumUnits,
                    cumPoints,
                    cumUnits == 0 ? 0.0 : cumPoints / cumUnits));
        }
        return out;
    }

    /** Overall CGPA across every course. */
    public double cgpa(List<Course> courses) {
        return gpa(courses);
    }
}
