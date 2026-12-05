package gpa.model;

import java.util.Objects;

/** One course result for one semester. */
public final class Course {
    private final String semester;
    private final String code;
    private final String title;
    private final double units;
    private final String grade;

    public Course(String semester, String code, String title, double units, String grade) {
        this.semester = semester;
        this.code = code;
        this.title = title;
        this.units = units;
        this.grade = grade;
    }

    public String semester() { return semester; }

    public String code() { return code; }

    public String title() { return title; }

    public double units() { return units; }

    public String grade() { return grade; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Course)) return false;
        Course c = (Course) o;
        return Double.compare(units, c.units) == 0
                && semester.equals(c.semester) && code.equals(c.code)
                && title.equals(c.title) && grade.equals(c.grade);
    }

    @Override
    public int hashCode() {
        return Objects.hash(semester, code, title, units, grade);
    }

    @Override
    public String toString() {
        return "Course[" + semester + ", " + code + ", " + title + ", " + units + ", " + grade + "]";
    }
}
