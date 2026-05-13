public class JavaMaster {
    public static void main(String[] args) {
        String studentName = "Kabita";
        int[] marks = {85, 92, 76, 88, 95};

        int totalMarks = calculateTotal(marks);
        double averageMarks = calculateAverage(totalMarks, marks.length);
        int highestMarks = findHighestMarks(marks);
        String grade = calculateGrade(averageMarks);

        System.out.println("Java Master Score Report");
        System.out.println("----------------------------");
        System.out.println("Student Name: " + studentName);
        System.out.println("Total Subjects: " + marks.length);
        System.out.println("Total Marks: " + totalMarks);
        System.out.println("Average Marks: " + averageMarks);
        System.out.println("Highest Marks: " + highestMarks);
        System.out.println("Grade: " + grade);

        if (averageMarks >= 70) {
            System.out.println("Status: Excellent work, keep learning Java");
        } else {
            System.out.println("Status: Keep practicing, you can improve");
        }
    }

    public static int calculateTotal(int[] marks) {
        int total = 0;

        for (int mark : marks) {
            total += mark;
        }

        return total;
    }

    public static double calculateAverage(int totalMarks, int totalSubjects) {
        return (double) totalMarks / totalSubjects;
    }

    public static int findHighestMarks(int[] marks) {
        int highest = marks[0];

        for (int mark : marks) {
            if (mark > highest) {
                highest = mark;
            }
        }

        return highest;
    }

    public static String calculateGrade(double averageMarks) {
        if (averageMarks >= 90) {
            return "A+";
        }

        if (averageMarks >= 80) {
            return "A";
        }

        if (averageMarks >= 70) {
            return "B";
        }

        if (averageMarks >= 60) {
            return "C";
        }

        return "F";
    }
}
