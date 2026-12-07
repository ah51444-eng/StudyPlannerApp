public class Course {
    private String courseCode;
    private String courseName;
    private int creditHours;
    private double targetGrade;
    private double currentGrade;

    public Course(String courseCode, String courseName, int creditHours, double targetGrade, double currentGrade) {
        setCourseCode(courseCode);
        setCourseName(courseName);
        setCreditHours(creditHours);
        setTargetGrade(targetGrade);
        setCurrentGrade(currentGrade);
    }

    public String getCourseCode() {
        return courseCode;
    }

    public void setCourseCode(String courseCode) {
        if (courseCode == null || courseCode.trim().isEmpty()) {
            throw new IllegalArgumentException("Course code cannot be empty.");
        }
        // Clean and format alphanumeric characters into uppercase code (e.g., "csci1301" -> "CSCI1301")
        StringBuilder cleaned = new StringBuilder();
        String raw = courseCode.trim().toUpperCase();
        for (int i = 0; i < raw.length(); i++) {
            char ch = raw.charAt(i);
            if (Character.isLetterOrDigit(ch)) {
                cleaned.append(ch);
            }
        }
        if (cleaned.length() < 2) {
            throw new IllegalArgumentException("Course code must contain letters or numbers.");
        }
        this.courseCode = cleaned.toString();
    }

    public String getCourseName() {
        return courseName;
    }

    public void setCourseName(String courseName) {
        if (courseName == null || courseName.trim().isEmpty()) {
            throw new IllegalArgumentException("Course name cannot be empty.");
        }
        this.courseName = courseName.trim();
    }

    public int getCreditHours() {
        return creditHours;
    }

    public void setCreditHours(int creditHours) {
        if (creditHours < 1 || creditHours > 6) {
            throw new IllegalArgumentException("Credit hours must be between 1 and 6.");
        }
        this.creditHours = creditHours;
    }

    public double getTargetGrade() {
        return targetGrade;
    }

    public void setTargetGrade(double targetGrade) {
        if (targetGrade < 0.0 || targetGrade > 100.0) {
            throw new IllegalArgumentException("Target grade must be between 0 and 100.");
        }
        this.targetGrade = targetGrade;
    }

    public double getCurrentGrade() {
        return currentGrade;
    }

    public void setCurrentGrade(double currentGrade) {
        if (currentGrade < 0.0 || currentGrade > 100.0) {
            throw new IllegalArgumentException("Current grade must be between 0 and 100.");
        }
        this.currentGrade = currentGrade;
    }

    public double pointsToTarget() {
        return Math.max(0.0, targetGrade - currentGrade);
    }

    public String getLetterStatus() {
        if (currentGrade >= targetGrade) {
            return "On Track";
        } else if (pointsToTarget() <= 5.0) {
            return "Close";
        } else {
            return "Needs Push";
        }
    }

    public String toFileString() {
        return courseCode + "|" + courseName + "|" + creditHours + "|" + targetGrade + "|" + currentGrade;
    }

    public static Course fromFileString(String line) {
        String[] parts = line.split("\\|");
        if (parts.length != 5) {
            throw new IllegalArgumentException("Invalid course record: " + line);
        }
        return new Course(
            parts[0],
            parts[1],
            Integer.parseInt(parts[2]),
            Double.parseDouble(parts[3]),
            Double.parseDouble(parts[4])
        );
    }

    @Override
    public String toString() {
        return String.format("%s - %s (%d cr) | Current: %.1f%% | Target: %.1f%% | %s",
            courseCode, courseName, creditHours, currentGrade, targetGrade, getLetterStatus());
    }
}