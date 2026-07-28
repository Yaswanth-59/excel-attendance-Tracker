package project.reconciliation.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import project.reconciliation.model.ComparisonResult;
import project.reconciliation.model.Student;
import project.reconciliation.model.UploadHistory;
import project.reconciliation.repository.ComparisonResultRepository;
import project.reconciliation.repository.UploadHistoryRepository;
import project.reconciliation.service.ExcelComparisonService;

import java.io.ByteArrayInputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import jakarta.servlet.http.HttpSession;
@Controller
public class ExcelComparisonController {

    @Autowired
    private ExcelComparisonService service;

    @Autowired
    private ComparisonResultRepository repository;

    @Autowired
    private UploadHistoryRepository historyRepository;

    /* =========================
       HOME PAGE
    ========================= */
    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("history", historyRepository.findAll());
        return "index";
    }

    /* =========================
       COMPARE FILES
    ========================= */
@PostMapping("/compare")
public String compare(
        @RequestParam("file1") MultipartFile file1,
        @RequestParam("file2") MultipartFile file2,
        @RequestParam(value = "keyColumn", defaultValue = "RollNo") String keyColumn,
        Model model,
        HttpSession session) {

    try {

        if (file1.isEmpty() || file2.isEmpty()) {
            model.addAttribute("message",
                    "Please upload both Excel files!");
            return "index";
        }

        ComparisonResult result =
                service.compareFiles(file1, file2, keyColumn);

        List<Student> attendanceList =
                service.compareAttendance(file1, file2);

        int total = attendanceList.size();

        int eligible = (int) attendanceList.stream()
                .filter(s -> "Eligible".equalsIgnoreCase(s.getStatus()))
                .count();

        int notEligible = total - eligible;

        result.setTotalStudents(total);
        result.setEligibleStudents(eligible);
        result.setNotEligibleStudents(notEligible);
        result.setComparedAt(LocalDateTime.now());

        repository.save(result);

        UploadHistory history = new UploadHistory();
        history.setFile1Name(file1.getOriginalFilename());
        history.setFile2Name(file2.getOriginalFilename());
        history.setUploadedAt(LocalDateTime.now());

        historyRepository.save(history);

        model.addAttribute("result", result);
        model.addAttribute("attendanceList", attendanceList);

        // IMPORTANT
        session.setAttribute("attendanceList", attendanceList);

        model.addAttribute("history", historyRepository.findAll());

        model.addAttribute("message",
                "Comparison Completed Successfully!");

    } catch (Exception e) {

        e.printStackTrace();

        model.addAttribute("message",
                "Error while processing Excel files : "
                        + e.getMessage());
    }

    return "index";
}
    

    /* =========================
       DOWNLOAD DIFFERENCE REPORT
    ========================= */
    @PostMapping("/download")
    public ResponseEntity<InputStreamResource> download(
            @RequestParam("file1") MultipartFile file1,
            @RequestParam("file2") MultipartFile file2,
            @RequestParam(value = "keyColumn",
                    defaultValue = "RollNo") String keyColumn)
            throws Exception {

        ByteArrayInputStream report =
                service.generateDifferenceReport(
                        file1,
                        file2,
                        keyColumn);

        String fileName =
                "Difference_Report_" +
                        LocalDateTime.now().format(
                                DateTimeFormatter.ofPattern(
                                        "yyyyMMdd_HHmmss"))
                        + ".xlsx";

        HttpHeaders headers = new HttpHeaders();

        headers.setContentDisposition(
                ContentDisposition.attachment()
                        .filename(fileName)
                        .build());

        headers.setContentType(
                MediaType.parseMediaType(
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));

        return ResponseEntity.ok()
                .headers(headers)
                .body(new InputStreamResource(report));
    }
@PostMapping("/downloadFullReport")
public ResponseEntity<InputStreamResource> downloadFullReport(
        @RequestParam("file1") MultipartFile file1,
        @RequestParam("file2") MultipartFile file2,
        @RequestParam(value = "keyColumn",
                defaultValue = "RollNo") String keyColumn)
        throws Exception {

    ByteArrayInputStream report =
            service.generateFullComparisonReport(
                    file1,
                    file2,
                    keyColumn);

    String fileName =
            "Full_Comparison_Report_" +
                    LocalDateTime.now().format(
                            DateTimeFormatter.ofPattern(
                                    "yyyyMMdd_HHmmss"))
                    + ".xlsx";

    HttpHeaders headers = new HttpHeaders();

    headers.setContentDisposition(
            ContentDisposition.attachment()
                    .filename(fileName)
                    .build());

    headers.setContentType(
            MediaType.parseMediaType(
                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));

    return ResponseEntity.ok()
            .headers(headers)
            .body(new InputStreamResource(report));
}
    /* =========================
       DOWNLOAD ATTENDANCE REPORT
    ========================= */
    @PostMapping("/downloadAttendance")
public ResponseEntity<InputStreamResource> downloadAttendance(
        HttpSession session)
        throws Exception {

    List<Student> list =
            (List<Student>) session.getAttribute("attendanceList");

    if (list == null || list.isEmpty()) {
        return ResponseEntity.badRequest().build();
    }

    ByteArrayInputStream excel =
            service.generateAttendanceExcel(list);

    String fileName =
            "Attendance_Report_" +
                    LocalDateTime.now().format(
                            DateTimeFormatter.ofPattern(
                                    "yyyyMMdd_HHmmss"))
                    + ".xlsx";

    HttpHeaders headers = new HttpHeaders();

    headers.setContentDisposition(
            ContentDisposition.attachment()
                    .filename(fileName)
                    .build());

    headers.setContentType(
            MediaType.parseMediaType(
                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));

    return ResponseEntity.ok()
            .headers(headers)
            .body(new InputStreamResource(excel));
}

    /* =========================
       RESULTS PAGE
    ========================= */
    @GetMapping("/results")
    public String results(Model model) {

        model.addAttribute(
                "results",
                repository.findAll());

        model.addAttribute(
                "history",
                historyRepository.findAll());

        return "results";
    }
}