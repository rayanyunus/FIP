package gpa.model;

/** GPA for one semester plus the running (cumulative) figures up to and including it. */
public final class SemesterSummary {
    private final String semester;
    private final double units;
    private final double qualityPoints;
    private final double gpa;
    private final double cumulativeUnits;
    private final double cumulativeQualityPoints;
    private final double cgpa;

    public SemesterSummary(String semester, double units, double qualityPoints, double gpa,
                           double cumulativeUnits, double cumulativeQualityPoints, double cgpa) {
        this.semester = semester;
        this.units = units;
        this.qualityPoints = qualityPoints;
        this.gpa = gpa;
        this.cumulativeUnits = cumulativeUnits;
        this.cumulativeQualityPoints = cumulativeQualityPoints;
        this.cgpa = cgpa;
    }

    public String semester() { return semester; }

    public double units() { return units; }

    public double qualityPoints() { return qualityPoints; }

    public double gpa() { return gpa; }

    public double cumulativeUnits() { return cumulativeUnits; }

    public double cumulativeQualityPoints() { return cumulativeQualityPoints; }

    public double cgpa() { return cgpa; }
}
