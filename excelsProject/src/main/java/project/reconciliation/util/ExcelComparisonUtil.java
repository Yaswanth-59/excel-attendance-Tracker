package project.reconciliation.util;

import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.*;

import org.apache.commons.csv.*;

public class ExcelComparisonUtil {

    /* =========================
       LOAD CSV (FLEXIBLE)
    ========================= */
    public static Map<String, CSVRecord> loadCSVData(String filePath, String keyColumn) throws IOException {

        Map<String, CSVRecord> map = new HashMap<>();

        try (FileReader reader = new FileReader(filePath)) {

            Iterable<CSVRecord> records =
                    CSVFormat.DEFAULT.withFirstRecordAsHeader().parse(reader);

            for (CSVRecord record : records) {

                String key = record.get(keyColumn).trim().toLowerCase();

                if (!key.isEmpty()) {
                    map.put(key, record);
                }
            }
        }
        return map;
    }

    /* =========================
       COMPARE FILES (FEATURE 1 + 2)
    ========================= */
    public static Map<String, String> compare(
            Map<String, CSVRecord> file1,
            Map<String, CSVRecord> file2) {

        Map<String, String> mismatches = new HashMap<>();

        for (String key : file1.keySet()) {

            CSVRecord r1 = file1.get(key);
            CSVRecord r2 = file2.get(key);

            if (r2 == null) {
                mismatches.put(key, "Missing in File2");
                continue;
            }

            StringBuilder diff = new StringBuilder();

            for (String header : r1.toMap().keySet()) {

                String v1 = r1.get(header).trim();
                String v2 = r2.isMapped(header) ? r2.get(header).trim() : "";

                if (!v1.equalsIgnoreCase(v2)) {
                    diff.append(header)
                        .append(" [")
                        .append(v1)
                        .append(" vs ")
                        .append(v2)
                        .append("], ");
                }
            }

            if (diff.length() > 0) {
                mismatches.put(key, diff.toString());
            }
        }

        return mismatches;
    }

    /* =========================
       WRITE REPORT (IMPROVED)
    ========================= */
    public static void writeReport(Map<String,String> mismatches)
            throws IOException {

        try (CSVPrinter printer =
                     new CSVPrinter(new FileWriter("comparison_report.csv"),
                             CSVFormat.DEFAULT.withHeader("Key","Mismatch Details"))) {

            for (var entry : mismatches.entrySet()) {
                printer.printRecord(entry.getKey(), entry.getValue());
            }
        }
    }

    /* ===============================
       SAFE PARSE INT
    =============================== */
    private static int parseIntSafe(String value) {
        try {
            return (value != null && value.matches("\\d+"))
                    ? Integer.parseInt(value) : 0;
        } catch (Exception e) {
            return 0;
        }
    }

    /* ===============================
       ATTENDANCE CALCULATION (SAFE)
    =============================== */
    public static List<Map<String, String>> calculateAttendance(
            Map<String, CSVRecord> data) {

        List<Map<String, String>> list = new ArrayList<>();

        for (String key : data.keySet()) {

            CSVRecord record = data.get(key);

            try {
                String name = record.get("Name");

                int total = parseIntSafe(record.get("TotalClasses"));
                int attended = parseIntSafe(record.get("AttendedClasses"));

                double percentage = total == 0 ? 0 :
                        (attended * 100.0) / total;

                String status = (percentage >= 75) ?
                        "Eligible" : "Not Eligible";

                Map<String, String> student = new HashMap<>();
                student.put("id", key);
                student.put("name", name);
                student.put("percentage", String.format("%.2f", percentage));
                student.put("status", status);

                list.add(student);

            } catch (Exception e) {
                // skip invalid row
            }
        }

        return list;
    }

    /* ===============================
       COMPARE ATTENDANCE (IMPROVED)
    =============================== */
    public static List<Map<String, String>> compareAttendance(
            Map<String, CSVRecord> file1,
            Map<String, CSVRecord> file2) {

        List<Map<String, String>> result = new ArrayList<>();

        for (String key : file2.keySet()) {

            if (!file1.containsKey(key)) continue;

            CSVRecord r2 = file2.get(key);

            try {
                String name = r2.get("Name");

                int total = parseIntSafe(r2.get("TotalClasses"));
                int attended = parseIntSafe(r2.get("AttendedClasses"));

                double percentage = total == 0 ? 0 :
                        (attended * 100.0) / total;

                String status = (percentage >= 75) ?
                        "Eligible" : "Not Eligible";

                Map<String, String> student = new HashMap<>();
                student.put("id", key);
                student.put("name", name);
                student.put("percentage", String.format("%.2f", percentage));
                student.put("status", status);

                result.add(student);

            } catch (Exception e) {
                // ignore bad row
            }
        }

        return result;
    }
}