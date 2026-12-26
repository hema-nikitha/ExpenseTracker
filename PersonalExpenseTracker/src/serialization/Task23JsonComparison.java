package serialization;

import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

// Task 23: Java serialization vs JSON
// Real projects use a JSON library (Jackson / Gson). Spring Boot includes Jackson.
// Here we build simple JSON by hand, so it runs without any library.

public class Task23JsonComparison {

    public static void main(String[] args) throws Exception {
        List<Student> students = new ArrayList<>();
        students.add(new Student(1, "Hema", 92.5));
        students.add(new Student(2, "Ravi", 85.0));
        students.add(new Student(3, "Sita", 78.5));

        // 1. Java serialization
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream("students_compare.ser"))) {
            out.writeObject(students);
        }

        // 2. JSON
        String json = toJson(students);
        try (BufferedWriter bw = new BufferedWriter(new FileWriter("students.json"))) {
            bw.write(json);
        }

        System.out.println("JSON text:\n" + json + "\n");

        // Read JSON back into objects
        List<Student> fromJson = fromJson(json);
        System.out.println("Read back from JSON: " + fromJson + "\n");

        System.out.printf("%-24s %-14s %-14s%n", "", "Java .ser", "JSON");
        System.out.printf("%-24s %-14s %-14s%n", "File size",
                new File("students_compare.ser").length() + " bytes", new File("students.json").length() + " bytes");
        System.out.printf("%-24s %-14s %-14s%n", "Human readable", "No", "Yes");
        System.out.printf("%-24s %-14s %-14s%n", "Other languages", "Java only", "Any language");
        System.out.printf("%-24s %-14s %-14s%n", "Needs Serializable", "Yes", "No");
        System.out.printf("%-24s %-14s %-14s%n", "Breaks if class changes", "Often", "Rarely");
        System.out.printf("%-24s %-14s %-14s%n", "Used in REST APIs", "No", "Yes");
    }

    static String toJson(List<Student> list) {
        StringBuilder sb = new StringBuilder("[\n");
        for (int i = 0; i < list.size(); i++) {
            Student s = list.get(i);
            sb.append("  {\"id\": ").append(s.getId())
              .append(", \"name\": \"").append(s.getName()).append("\"")
              .append(", \"marks\": ").append(s.getMarks()).append("}");
            if (i < list.size() - 1) {
                sb.append(",");
            }
            sb.append("\n");
        }
        return sb.append("]").toString();
    }

    // Very simple reader that works only for this exact format (a library does this properly)
    static List<Student> fromJson(String json) {
        List<Student> list = new ArrayList<>();
        Pattern p = Pattern.compile("\\{\"id\": (\\d+), \"name\": \"([^\"]*)\", \"marks\": ([\\d.]+)\\}");
        Matcher m = p.matcher(json);
        while (m.find()) {
            list.add(new Student(Integer.parseInt(m.group(1)), m.group(2), Double.parseDouble(m.group(3))));
        }
        return list;
    }
}
