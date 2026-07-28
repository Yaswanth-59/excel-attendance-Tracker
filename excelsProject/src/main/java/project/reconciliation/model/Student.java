package project.reconciliation.model;

public class Student {

    private String roll;
    private String name;
    private double percentage;
    private String status;

    public Student(String roll, String name, double percentage, String status) {
        this.roll = roll;
        this.name = name;
        this.percentage = percentage;
        this.status = status;
    }

    public String getRoll() { return roll; }
    public String getName() { return name; }
    public double getPercentage() { return percentage; }
    public String getStatus() { return status; }
}