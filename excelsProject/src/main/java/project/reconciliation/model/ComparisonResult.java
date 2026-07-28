package project.reconciliation.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "comparison_results")
public class ComparisonResult {

    /* ===============================
       PRIMARY KEY
    =============================== */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /* ===============================
       FILE DETAILS
    =============================== */
    private String file1Name;
    private String file2Name;

    /* ===============================
       FILE RECORD COUNT
    =============================== */
    private int totalFile1;
    private int totalFile2;

    /* ===============================
       COMPARISON RESULT
    =============================== */
    private int matched;
    private int mismatched;
    private int missingInFile1;
    private int missingInFile2;

    /* ===============================
       🔥 MISMATCH DETAILS (FEATURE 2)
    =============================== */
    @ElementCollection
    @CollectionTable(name = "mismatch_details",
            joinColumns = @JoinColumn(name = "comparison_id"))
    @Column(name = "detail", length = 2000)
    private List<String> mismatchDetails;

    /* ===============================
       TIMESTAMP
    =============================== */
    private LocalDateTime comparedAt;

    /* ===============================
       ATTENDANCE SUMMARY
    =============================== */
    private int totalStudents;
    private int eligibleStudents;
    private int notEligibleStudents;

    /* ===============================
       CONSTRUCTOR
    =============================== */
    public ComparisonResult() {}

    /* ===============================
       GETTERS & SETTERS
    =============================== */

    public Long getId() {
        return id;
    }

    public String getFile1Name() {
        return file1Name;
    }

    public void setFile1Name(String file1Name) {
        this.file1Name = file1Name;
    }

    public String getFile2Name() {
        return file2Name;
    }

    public void setFile2Name(String file2Name) {
        this.file2Name = file2Name;
    }

    public int getTotalFile1() {
        return totalFile1;
    }

    public void setTotalFile1(int totalFile1) {
        this.totalFile1 = totalFile1;
    }

    public int getTotalFile2() {
        return totalFile2;
    }

    public void setTotalFile2(int totalFile2) {
        this.totalFile2 = totalFile2;
    }

    public int getMatched() {
        return matched;
    }

    public void setMatched(int matched) {
        this.matched = matched;
    }

    public int getMismatched() {
        return mismatched;
    }

    public void setMismatched(int mismatched) {
        this.mismatched = mismatched;
    }

    public int getMissingInFile1() {
        return missingInFile1;
    }

    public void setMissingInFile1(int missingInFile1) {
        this.missingInFile1 = missingInFile1;
    }

    public int getMissingInFile2() {
        return missingInFile2;
    }

    public void setMissingInFile2(int missingInFile2) {
        this.missingInFile2 = missingInFile2;
    }

    public List<String> getMismatchDetails() {
        return mismatchDetails;
    }

    public void setMismatchDetails(List<String> mismatchDetails) {
        this.mismatchDetails = mismatchDetails;
    }

    public LocalDateTime getComparedAt() {
        return comparedAt;
    }

    public void setComparedAt(LocalDateTime comparedAt) {
        this.comparedAt = comparedAt;
    }

    public int getTotalStudents() {
        return totalStudents;
    }

    public void setTotalStudents(int totalStudents) {
        this.totalStudents = totalStudents;
    }

    public int getEligibleStudents() {
        return eligibleStudents;
    }

    public void setEligibleStudents(int eligibleStudents) {
        this.eligibleStudents = eligibleStudents;
    }

    public int getNotEligibleStudents() {
        return notEligibleStudents;
    }

    public void setNotEligibleStudents(int notEligibleStudents) {
        this.notEligibleStudents = notEligibleStudents;
    }

    /* ===============================
       DEBUG (OPTIONAL)
    =============================== */
    @Override
    public String toString() {
        return "ComparisonResult{" +
                "file1='" + file1Name + '\'' +
                ", file2='" + file2Name + '\'' +
                ", matched=" + matched +
                ", mismatched=" + mismatched +
                '}';
    }
}