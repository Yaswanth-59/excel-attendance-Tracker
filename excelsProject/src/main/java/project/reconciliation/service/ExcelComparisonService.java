package project.reconciliation.service;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import project.reconciliation.model.ComparisonResult;
import project.reconciliation.model.Student;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.*;

@Service
public class ExcelComparisonService {
private Map<String, Map<String, String>> readExcel(MultipartFile file) throws Exception {

    Map<String, Map<String, String>> data = new HashMap<>();

    Workbook wb = WorkbookFactory.create(file.getInputStream());
    Sheet sheet = wb.getSheetAt(0);

    DataFormatter formatter = new DataFormatter();

    Row header = sheet.getRow(0);
    List<String> headers = new ArrayList<>();

    for (Cell c : header) {
        headers.add(formatter.formatCellValue(c).trim());
    }

    for (int i = 1; i <= sheet.getLastRowNum(); i++) {

        Row row = sheet.getRow(i);
        if (row == null) continue;

        Cell keyCell = row.getCell(0);
        if (keyCell == null) continue;

        String key = formatter.formatCellValue(keyCell).trim();
        if (key.isEmpty()) continue;

        Map<String, String> rowData = new HashMap<>();

        for (int j = 0; j < headers.size(); j++) {

            Cell cell = row.getCell(j);

            rowData.put(
                    headers.get(j),
                    cell == null ? "" : formatter.formatCellValue(cell).trim()
            );
        }

        data.put(key, rowData);
    }

    wb.close();
    return data;
}

private Map<String, Map<String, String>> reMapByColumn(
        Map<String, Map<String, String>> data,
        String column) {

    Map<String, Map<String, String>> result = new HashMap<>();

    for (Map<String, String> row : data.values()) {

        String key = row.getOrDefault(column, "").trim();

        if (!key.isEmpty()) {
            result.put(key, row);
        }
    }

    return result;
}

public ComparisonResult compareFiles(
        MultipartFile f1,
        MultipartFile f2,
        String keyColumn) throws Exception {

    Map<String, Map<String, String>> d1 =
            reMapByColumn(readExcel(f1), keyColumn);

    Map<String, Map<String, String>> d2 =
            reMapByColumn(readExcel(f2), keyColumn);

    int matched = 0;
    int mismatched = 0;
    int missing1 = 0;
    int missing2 = 0;

    List<String> mismatchDetails = new ArrayList<>();

    for (String key : d1.keySet()) {

        if (!d2.containsKey(key)) {
            missing2++;
            continue;
        }

        Map<String, String> r1 = d1.get(key);
        Map<String, String> r2 = d2.get(key);

        boolean match = true;

        for (String col : r1.keySet()) {

            String v1 = r1.getOrDefault(col, "");
            String v2 = r2.getOrDefault(col, "");

            if (!v1.equalsIgnoreCase(v2)) {

                match = false;

                mismatchDetails.add(
                        "Key=" + key +
                        ", Column=" + col +
                        ", File1=" + v1 +
                        ", File2=" + v2
                );
            }
        }

        if (match)
            matched++;
        else
            mismatched++;
    }

    for (String key : d2.keySet()) {
        if (!d1.containsKey(key))
            missing1++;
    }

    ComparisonResult result = new ComparisonResult();

    result.setFile1Name(f1.getOriginalFilename());
    result.setFile2Name(f2.getOriginalFilename());

    result.setTotalFile1(d1.size());
    result.setTotalFile2(d2.size());

    result.setMatched(matched);
    result.setMismatched(mismatched);

    result.setMissingInFile1(missing1);
    result.setMissingInFile2(missing2);

    result.setMismatchDetails(mismatchDetails);

    return result;
}

public List<Student> compareAttendance(
        MultipartFile file1,
        MultipartFile file2) throws Exception {

    Map<String, Map<String, String>> data =
            readExcel(file2);

    List<Student> list = new ArrayList<>();

    for (String roll : data.keySet()) {

        Map<String, String> row = data.get(roll);

        int total =
                parseIntSafe(row.get("TotalClasses"));

        int attended =
                parseIntSafe(row.get("AttendedClasses"));

        double percentage =
                total == 0 ? 0 :
                        (attended * 100.0) / total;

        String status =
                percentage >= 75
                        ? "Eligible"
                        : "Not Eligible";

        list.add(
                new Student(
                        roll,
                        row.getOrDefault("Name", "Unknown"),
                        percentage,
                        status
                )
        );
    }

    return list;
}

private int parseIntSafe(String value) {

    try {

        if (value == null)
            return 0;

        return Integer.parseInt(value.trim());

    } catch (Exception e) {
        return 0;
    }
}

public ByteArrayInputStream generateDifferenceReport(
        MultipartFile f1,
        MultipartFile f2,
        String keyColumn) throws Exception {

    Workbook wb = new XSSFWorkbook();
    Sheet sheet = wb.createSheet("Difference Report");

    Row header = sheet.createRow(0);

    header.createCell(0).setCellValue("Key");
    header.createCell(1).setCellValue("Column");
    header.createCell(2).setCellValue("File1 Value");
    header.createCell(3).setCellValue("File2 Value");
    header.createCell(4).setCellValue("Status");

    Map<String, Map<String, String>> d1 =
            reMapByColumn(readExcel(f1), keyColumn);

    Map<String, Map<String, String>> d2 =
            reMapByColumn(readExcel(f2), keyColumn);

    int rowNum = 1;

    for (String key : d1.keySet()) {

        if (!d2.containsKey(key)) {

            Row row = sheet.createRow(rowNum++);

            row.createCell(0).setCellValue(key);
            row.createCell(1).setCellValue("-");
            row.createCell(2).setCellValue("Present");
            row.createCell(3).setCellValue("Missing");
            row.createCell(4).setCellValue("Missing In File2");

            continue;
        }

        Map<String, String> r1 = d1.get(key);
        Map<String, String> r2 = d2.get(key);

        for (String col : r1.keySet()) {

            String v1 = r1.getOrDefault(col, "");
            String v2 = r2.getOrDefault(col, "");

            if (!v1.equalsIgnoreCase(v2)) {

                Row row = sheet.createRow(rowNum++);

                row.createCell(0).setCellValue(key);
                row.createCell(1).setCellValue(col);
                row.createCell(2).setCellValue(v1);
                row.createCell(3).setCellValue(v2);
                row.createCell(4).setCellValue("Mismatch");
            }
        }
    }

    for (String key : d2.keySet()) {

        if (!d1.containsKey(key)) {

            Row row = sheet.createRow(rowNum++);

            row.createCell(0).setCellValue(key);
            row.createCell(1).setCellValue("-");
            row.createCell(2).setCellValue("Missing");
            row.createCell(3).setCellValue("Present");
            row.createCell(4).setCellValue("Missing In File1");
        }
    }

    if (rowNum == 1) {

        Row row = sheet.createRow(1);
        row.createCell(0).setCellValue("No Differences Found");
    }

    for (int i = 0; i < 5; i++) {
        sheet.autoSizeColumn(i);
    }

    ByteArrayOutputStream out =
            new ByteArrayOutputStream();

    wb.write(out);
    wb.close();

    return new ByteArrayInputStream(out.toByteArray());
}

public ByteArrayInputStream generateAttendanceExcel(
        List<Student> list) throws Exception {

    Workbook wb = new XSSFWorkbook();
    Sheet sheet = wb.createSheet("Attendance");

    Row header = sheet.createRow(0);

    header.createCell(0).setCellValue("Roll");
    header.createCell(1).setCellValue("Name");
    header.createCell(2).setCellValue("Percentage");
    header.createCell(3).setCellValue("Status");

    int rowNum = 1;

    for (Student s : list) {

        Row row = sheet.createRow(rowNum++);

        row.createCell(0).setCellValue(s.getRoll());
        row.createCell(1).setCellValue(s.getName());
        row.createCell(2).setCellValue(s.getPercentage());
        row.createCell(3).setCellValue(s.getStatus());
    }

    ByteArrayOutputStream out =
            new ByteArrayOutputStream();

    wb.write(out);
    wb.close();

    return new ByteArrayInputStream(out.toByteArray());
}
public ByteArrayInputStream generateFullComparisonReport(
        MultipartFile f1,
        MultipartFile f2,
        String keyColumn) throws Exception {

    Workbook wb = new XSSFWorkbook();
    Sheet sheet = wb.createSheet("Full Report");

    Row header = sheet.createRow(0);

    header.createCell(0).setCellValue("Key");
    header.createCell(1).setCellValue("Column");
    header.createCell(2).setCellValue("File1 Value");
    header.createCell(3).setCellValue("File2 Value");
    header.createCell(4).setCellValue("Status");

    Map<String, Map<String, String>> d1 =
            reMapByColumn(readExcel(f1), keyColumn);

    Map<String, Map<String, String>> d2 =
            reMapByColumn(readExcel(f2), keyColumn);

    int rowNum = 1;

    Set<String> allKeys = new HashSet<>();
    allKeys.addAll(d1.keySet());
    allKeys.addAll(d2.keySet());

    for (String key : allKeys) {

        if (!d1.containsKey(key)) {

            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(key);
            row.createCell(4).setCellValue("Missing In File1");
            continue;
        }

        if (!d2.containsKey(key)) {

            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(key);
            row.createCell(4).setCellValue("Missing In File2");
            continue;
        }

        Map<String,String> r1 = d1.get(key);
        Map<String,String> r2 = d2.get(key);

        for (String col : r1.keySet()) {

            String v1 = r1.getOrDefault(col, "");
            String v2 = r2.getOrDefault(col, "");

            Row row = sheet.createRow(rowNum++);

            row.createCell(0).setCellValue(key);
            row.createCell(1).setCellValue(col);
            row.createCell(2).setCellValue(v1);
            row.createCell(3).setCellValue(v2);

            if (v1.equalsIgnoreCase(v2))
                row.createCell(4).setCellValue("Matched");
            else
                row.createCell(4).setCellValue("Mismatch");
        }
    }

    ByteArrayOutputStream out = new ByteArrayOutputStream();

    wb.write(out);
    wb.close();

    return new ByteArrayInputStream(out.toByteArray());
}

}
