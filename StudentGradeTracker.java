import java.util.*;

public class StudentGradeTracker {
    static class Student {
        final String name;
        final double score;
        Student(String name, double score) { this.name = name; this.score = score; }
        String grade() {
            return score >= 90 ? "A" : score >= 75 ? "B" : score >= 60 ? "C" : score >= 40 ? "D" : "F";
        }
    }

    static final Scanner in = new Scanner(System.in);
    static final List<Student> students = new ArrayList<>();

    static String ask(String msg) {
        System.out.print(msg);
        if (!in.hasNextLine()) System.exit(0);
        return in.nextLine().trim();
    }

    static void add() {
        String name = ask("Student name: ");
        if (name.isEmpty()) { System.out.println("Name cannot be empty."); return; }
        try {
            double score = Double.parseDouble(ask("Score (0-100): "));
            if (!(score >= 0 && score <= 100)) { System.out.println("Score must be 0-100."); return; }
            students.add(new Student(name, score));
            System.out.println("Added.");
        } catch (NumberFormatException e) {
            System.out.println("Invalid number.");
        }
    }

    static void report() {
        if (students.isEmpty()) { System.out.println("No students yet."); return; }
        System.out.printf("%n%-20s %8s %6s%n", "Name", "Score", "Grade");
        double total = 0;
        Student high = students.get(0), low = students.get(0);
        for (Student s : students) {
            System.out.printf("%-20s %8.2f %6s%n", s.name, s.score, s.grade());
            total += s.score;
            if (s.score > high.score) high = s;
            if (s.score < low.score) low = s;
        }
        System.out.printf("Total students: %d%n", students.size());
        System.out.printf("Average: %.2f%n", total / students.size());
        System.out.printf("Highest: %.2f (%s)%n", high.score, high.name);
        System.out.printf("Lowest: %.2f (%s)%n", low.score, low.name);
    }

    public static void main(String[] args) {
        while (true) {
            switch (ask("\n1.Add student  2.Report  3.Exit\nChoice: ")) {
                case "1": add(); break;
                case "2": report(); break;
                case "3": return;
                default: System.out.println("Invalid choice.");
            }
        }
    }
}
