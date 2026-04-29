package org.atuluttam;

import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
public class IssuedBooks
{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public int id;

    @ManyToOne
    @JoinColumn(name = "book_id")
    public Book book;

    @ManyToOne
    @JoinColumn(name = "student_id")
    public Student student;

    public LocalDate issueDate;
    public LocalDate returnDate;
    public LocalDate dueDate;

    public double fine;

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }
    public Book getBook() {
        return book;
    }

    public void setBook(Book book) {
        this.book = book;
    }

    public Student getStudent() {
        return student;
    }

    public void setStudent(Student student) {
        this.student = student;
    }

    public LocalDate getIssueDate() {
        return issueDate;
    }

    public void setIssueDate(LocalDate issueDate) {
        this.issueDate = issueDate;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }

    public void setReturnDate(LocalDate returnDate) {
        this.returnDate = returnDate;
    }

    public double getFine() {
        return fine;
    }

    public void setFine(double fine) {
        this.fine = fine;
    }

    public IssuedBooks() {
    }

    public IssuedBooks(Book book, Student student, LocalDate issueDate, LocalDate returnDate, double fine) {
        this.book = book;
        this.student = student;
        this.issueDate = issueDate;
        this.returnDate = returnDate;
        this.fine = fine;
    }

    @Override
    public String toString() {
        return "IssuedBooks{" +
                "id=" + id +
                ", book=" + book.getTitle() +
                ", student=" + student.getName() +
                ", issueDate=" + issueDate +
                ", returnDate=" + returnDate +
                ", fine=" + fine +
                '}';
    }
}
