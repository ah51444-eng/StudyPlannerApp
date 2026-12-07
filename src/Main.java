import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Scanner;

public class Main {
    private static final String DATA_FILE = "data/sessions.txt";
    private static final String[] DAYS = {"Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"};

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        ArrayList<Course> courses = new ArrayList<>();
        ArrayList<StudySession> sessions = new ArrayList<>();

        seedSampleData(courses, sessions);
        loadFromFile(courses, sessions);

        boolean running = true;
        while (running) {
            printMenu();
            System.out.print("Choose an option: ");
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    addCourse(scanner, courses);
                    break;
                case "2":
                    addStudySession(scanner, sessions);
                    break;
                case "3":
                    displayCourses(courses);
                    break;
                case "4":
                    displaySessions(sessions);
                    break;
                case "5":
                    displayWeeklyGrid(courses, sessions);
                    break;
                case "6":
                    saveToFile(courses, sessions);
                    break;
                case "0":
                    saveToFile(courses, sessions);
                    running = false;
                    System.out.println("Saved progress and exited. Good luck with your coursework!");
                    break;
                default:
                    System.out.println("Invalid menu selection. Please enter 0-6.");
                    break;
            }
        }

        scanner.close();
    }

    private static void printMenu() {
        System.out.println("\n=== Campus Study Session & Grade Planner ===");
        System.out.println("1. Add a course");
        System.out.println("2. Log a study session");
        System.out.println("3. View courses & grade gap");
        System.out.println("4. View logged study sessions");
        System.out.println("5. View course-by-day study minutes (2D table)");
        System.out.println("6. Save data to file");
        System.out.println("0. Save & exit");
    }

    private static void seedSampleData(ArrayList<Course> courses, ArrayList<StudySession> sessions) {
        courses.add(new Course("CSCI1301", "Programming Principles I", 4, 93.0, 91.5));
        courses.add(new Course("MATH1113", "Precalculus", 4, 90.0, 86.0));
        sessions.add(new StudySession("CSCI1301", "Mon", 60, 60, "Classes and encapsulation"));
        sessions.add(new StudySession("MATH1113", "Wed", 45, 30, "Trigonometric identities"));
    }

    private static void addCourse(Scanner scanner, ArrayList<Course> courses) {
        try {
            System.out.print("Course code (e.g., CSCI 1301): ");
            String code = scanner.nextLine();
            System.out.print("Course name: ");
            String name = scanner.nextLine();
            int credits = readIntInRange(scanner, "Credit hours (1-6): ", 1, 6);
            double target = readDoubleInRange(scanner, "Target grade (0-100): ", 0.0, 100.0);
            double current = readDoubleInRange(scanner, "Current grade (0-100): ", 0.0, 100.0);

            Course course = new Course(code, name, credits, target, current);
            courses.add(course);
            System.out.println("Added course: " + course);
        } catch (IllegalArgumentException e) {
            System.out.println("Could not add course: " + e.getMessage());
        }
    }

    private static void addStudySession(Scanner scanner, ArrayList<StudySession> sessions) {
        try {
            System.out.print("Course code (e.g., CSCI 1301): ");
            String code = scanner.nextLine();
            System.out.print("Day (Mon, Tue, Wed, Thu, Fri, Sat, Sun): ");
            String day = scanner.nextLine();
            int planned = readIntInRange(scanner, "Planned minutes (1-600): ", 1, 600);
            int completed = readIntInRange(scanner, "Completed minutes (0-600): ", 0, 600);
            System.out.print("Topic studied: ");
            String topic = scanner.nextLine();

            StudySession session = new StudySession(code, day, planned, completed, topic);
            sessions.add(session);
            System.out.println("Logged session: " + session);
        } catch (IllegalArgumentException e) {
            System.out.println("Could not log session: " + e.getMessage());
        }
    }

    private static void displayCourses(ArrayList<Course> courses) {
        System.out.println("\n--- Courses ---");
        if (courses.isEmpty()) {
            System.out.println("No courses recorded yet.");
            return;
        }
        double weightedSum = 0.0;
        int totalCredits = 0;

        for (Course c : courses) {
            System.out.printf("%s | Gap to target: %.1f pts%n", c.toString(), c.pointsToTarget());
            weightedSum += c.getCurrentGrade() * c.getCreditHours();
            totalCredits += c.getCreditHours();
        }

        if (totalCredits > 0) {
            double avg = Math.round((weightedSum / totalCredits) * 100.0) / 100.0;
            System.out.printf("Credit-weighted average: %.2f%%%n", avg);
        }
    }

    private static void displaySessions(ArrayList<StudySession> sessions) {
        System.out.println("\n--- Study Sessions ---");
        if (sessions.isEmpty()) {
            System.out.println("No study sessions logged yet.");
            return;
        }
        int totalCompleted = 0;
        for (int i = 0; i < sessions.size(); i++) {
            StudySession s = sessions.get(i);
            System.out.println((i + 1) + ". " + s.toString());
            totalCompleted += s.getCompletedMinutes();
        }
        System.out.println("Total completed study time: " + totalCompleted + " minutes");
    }

    private static void displayWeeklyGrid(ArrayList<Course> courses, ArrayList<StudySession> sessions) {
        System.out.println("\n--- Completed Minutes by Course & Day ---");
        if (courses.isEmpty()) {
            System.out.println("Add at least one course to view the table.");
            return;
        }

        // 2D array: rows = courses, columns = 7 days of the week
        double[][] minutesGrid = new double[courses.size()][DAYS.length];

        for (StudySession s : sessions) {
            int rowIndex = findCourseIndex(courses, s.getCourseCode());
            int colIndex = findDayIndex(s.getDayOfWeek());
            if (rowIndex != -1 && colIndex != -1) {
                minutesGrid[rowIndex][colIndex] += s.getCompletedMinutes();
            }
        }

        System.out.printf("%-10s", "Course");
        for (String day : DAYS) {
            System.out.printf("%7s", day);
        }
        System.out.printf("%8s%n", "Total");

        for (int r = 0; r < courses.size(); r++) {
            double rowTotal = 0.0;
            System.out.printf("%-10s", courses.get(r).getCourseCode());
            for (int c = 0; c < DAYS.length; c++) {
                System.out.printf("%7.0f", minutesGrid[r][c]);
                rowTotal += minutesGrid[r][c];
            }
            System.out.printf("%8.0f%n", rowTotal);
        }
    }

    private static int findCourseIndex(ArrayList<Course> courses, String code) {
        for (int i = 0; i < courses.size(); i++) {
            if (courses.get(i).getCourseCode().equalsIgnoreCase(code)) {
                return i;
            }
        }
        return -1;
    }

    private static int findDayIndex(String day) {
        String prefix = day.length() >= 3 ? day.substring(0, 3) : day;
        for (int i = 0; i < DAYS.length; i++) {
            if (DAYS[i].equalsIgnoreCase(prefix)) {
                return i;
            }
        }
        return -1;
    }

    private static int readIntInRange(Scanner scanner, String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                int value = Integer.parseInt(input);
                if (value < min || value > max) {
                    System.out.printf("Enter a whole number between %d and %d.%n", min, max);
                } else {
                    return value;
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid integer. Please try again.");
            }
        }
    }

    private static double readDoubleInRange(Scanner scanner, String prompt, double min, double max) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                double value = Double.parseDouble(input);
                if (Double.isNaN(value) || value < min || value > max) {
                    System.out.printf("Enter a number between %.1f and %.1f.%n", min, max);
                } else {
                    return value;
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid number. Please try again.");
            }
        }
    }

    private static void saveToFile(ArrayList<Course> courses, ArrayList<StudySession> sessions) {
        File file = new File(DATA_FILE);
        File parent = file.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            writer.write("COURSES:" + courses.size());
            writer.newLine();
            for (Course c : courses) {
                writer.write(c.toFileString());
                writer.newLine();
            }

            writer.write("SESSIONS:" + sessions.size());
            writer.newLine();
            for (StudySession s : sessions) {
                writer.write(s.toFileString());
                writer.newLine();
            }
            System.out.println("Data saved to " + DATA_FILE);
        } catch (IOException e) {
            System.out.println("Error saving file: " + e.getMessage());
        }
    }

    private static void loadFromFile(ArrayList<Course> courses, ArrayList<StudySession> sessions) {
        File file = new File(DATA_FILE);
        if (!file.exists()) {
            return;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            courses.clear();
            sessions.clear();
            String section = "";
            String line;

            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) {
                    continue;
                }
                if (line.startsWith("COURSES:")) {
                    section = "COURSES";
                    continue;
                }
                if (line.startsWith("SESSIONS:")) {
                    section = "SESSIONS";
                    continue;
                }

                if ("COURSES".equals(section)) {
                    courses.add(Course.fromFileString(line));
                } else if ("SESSIONS".equals(section)) {
                    sessions.add(StudySession.fromFileString(line));
                }
            }
            System.out.println("Loaded saved data from " + DATA_FILE);
        } catch (IOException | IllegalArgumentException e) {
            System.out.println("Warning: Could not cleanly load saved file (" + e.getMessage() + "). Using defaults.");
            courses.clear();
            sessions.clear();
            seedSampleData(courses, sessions);
        }
    }
}