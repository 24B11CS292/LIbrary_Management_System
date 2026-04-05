package model;

import java.sql.Date;
import java.sql.Timestamp;

public class Borrow {
    private int id;
    private int studentId;
    private int bookId;
    private Date borrowDate;
    private Timestamp submissionDatetime;
    private double fine;
    private String status;
    private boolean approved;

    // Getters and setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getStudentId() { return studentId; }
    public void setStudentId(int studentId) { this.studentId = studentId; }

    public int getBookId() { return bookId; }
    public void setBookId(int bookId) { this.bookId = bookId; }

    public Date getBorrowDate() { return borrowDate; }
    public void setBorrowDate(Date borrowDate) { this.borrowDate = borrowDate; }

    public Timestamp getSubmissionDatetime() { return submissionDatetime; }
    public void setSubmissionDatetime(Timestamp submissionDatetime) { this.submissionDatetime = submissionDatetime; }

    public double getFine() { return fine; }
    public void setFine(double fine) { this.fine = fine; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public boolean isApproved() { return approved; }
    public void setApproved(boolean approved) { this.approved = approved; }
}