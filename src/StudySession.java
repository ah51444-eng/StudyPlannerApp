public class StudySession {
    private String courseCode;
    private String dayOfWeek;
    private int plannedMinutes;
    private int completedMinutes;
    private String topic;

    public StudySession(String courseCode, String dayOfWeek, int plannedMinutes, int completedMinutes, String topic) {
        setCourseCode(courseCode);
        setDayOfWeek(dayOfWeek);
        setPlannedMinutes(plannedMinutes);
        setCompletedMinutes(completedMinutes);
        setTopic(topic);
    }

    public String getCourseCode() {
        return courseCode;
    }

    public void setCourseCode(String courseCode) {
        if (courseCode == null || courseCode.trim().isEmpty()) {
            throw new IllegalArgumentException("Course code cannot be empty.");
        }
        this.courseCode = courseCode.trim().toUpperCase().replaceAll("[^A-Z0-9]", "");
    }

    public String getDayOfWeek() {
        return dayOfWeek;
    }

    public void setDayOfWeek(String dayOfWeek) {
        if (dayOfWeek == null || dayOfWeek.trim().isEmpty()) {
            throw new IllegalArgumentException("Day of week cannot be empty.");
        }
        String trimmed = dayOfWeek.trim();
        this.dayOfWeek = Character.toUpperCase(trimmed.charAt(0)) + trimmed.substring(1).toLowerCase();
    }

    public int getPlannedMinutes() {
        return plannedMinutes;
    }

    public void setPlannedMinutes(int plannedMinutes) {
        if (plannedMinutes <= 0) {
            throw new IllegalArgumentException("Planned minutes must be greater than 0.");
        }
        this.plannedMinutes = plannedMinutes;
    }

    public int getCompletedMinutes() {
        return completedMinutes;
    }

    public void setCompletedMinutes(int completedMinutes) {
        if (completedMinutes < 0) {
            throw new IllegalArgumentException("Completed minutes cannot be negative.");
        }
        this.completedMinutes = completedMinutes;
    }

    public String getTopic() {
        return topic;
    }

    public void setTopic(String topic) {
        if (topic == null || topic.trim().isEmpty()) {
            throw new IllegalArgumentException("Topic cannot be empty.");
        }
        this.topic = topic.trim();
    }

    public double completionRatePercent() {
        double rawRate = ((double) completedMinutes / plannedMinutes) * 100.0;
        return Math.round(rawRate * 10.0) / 10.0;
    }

    public String toFileString() {
        return courseCode + "|" + dayOfWeek + "|" + plannedMinutes + "|" + completedMinutes + "|" + topic;
    }

    public static StudySession fromFileString(String line) {
        String[] parts = line.split("\\|");
        if (parts.length != 5) {
            throw new IllegalArgumentException("Invalid session record: " + line);
        }
        return new StudySession(
            parts[0],
            parts[1],
            Integer.parseInt(parts[2]),
            Integer.parseInt(parts[3]),
            parts[4]
        );
    }

    @Override
    public String toString() {
        return String.format("[%s] %s - %s: %d/%d min (%.1f%%)",
            dayOfWeek, courseCode, topic, completedMinutes, plannedMinutes, completionRatePercent());
    }
}