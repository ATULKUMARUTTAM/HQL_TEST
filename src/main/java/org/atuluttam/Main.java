package org.atuluttam;

import org.hibernate.SessionFactory;

import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        SessionFactory sf = HibernateUtil.getSessionFactory();
        Scanner sc = new Scanner(System.in);

        int choice;

        do {
            System.out.println("\n===== LIBRARY MENU =====");
            System.out.println("1. View All Students");
            System.out.println("2. View Available Books");
            System.out.println("3. View Issued Books");
            System.out.println("4. Issue Book");
            System.out.println("5. Return Book");
            System.out.println("6. Books Issued to Student");
            System.out.println("7. Total Fine Collected");
            System.out.println("8. Student-Book Details (JOIN)");
            System.out.println("9. Exit");
            System.out.print("Enter choice: ");

            choice = sc.nextInt();

            switch (choice) {

                case 1:
                    List<Student> students = Service.getAllStudents(sf);
                    students.forEach(System.out::println);
                    break;

                case 2:
                    List<Book> books = Service.getallAvailableBooks(sf);
                    books.forEach(System.out::println);
                    break;

                case 3:
                    List<IssuedBooks> issued = Service.getallIssuedBooks(sf);
                    issued.forEach(System.out::println);
                    break;

                case 4:
                    issueBookFlow(sf, sc);
                    break;

                case 5:
                    System.out.print("Enter IssuedBook ID to return: ");
                    int ibId = sc.nextInt();
                    Service.returnBook(sf, ibId);
                    break;

                case 6:
                    System.out.print("Enter Student ID: ");
                    int sid = sc.nextInt();
                    List<IssuedBooks> studentBooks =
                            Service.getBooksIssuedToStudent(sf, sid);
                    studentBooks.forEach(System.out::println);
                    break;

                case 7:
                    Double totalFine = Service.getTotalFineCollected(sf);
                    System.out.println("Total Fine Collected = ₹" + totalFine);
                    break;

                case 8:
                    List<Object[]> details = Service.getStudentBookDetails(sf);
                    for (Object[] row : details) {
                        System.out.println(row[0] + " → " + row[1]);
                    }
                    break;

                case 9:
                    System.out.println("Exiting...");
                    break;

                default:
                    System.out.println("Invalid choice!");
            }

        } while (choice != 9);

        sc.close();
        sf.close();
    }

    // 🔹 Issue Book Flow
    private static void issueBookFlow(SessionFactory sf, Scanner sc) {

        System.out.print("Enter Book ID: ");
        int bookId = sc.nextInt();

        System.out.print("Enter Student ID: ");
        int studentId = sc.nextInt();

        var session = sf.openSession();
        session.beginTransaction();

        Book book = session.find(Book.class, bookId);
        Student student = session.find(Student.class, studentId);

        if (book != null && student != null && !book.isIssued()) {

            LocalDate issueDate = LocalDate.now();
            LocalDate dueDate = issueDate.plusDays(7);

            IssuedBooks ib = new IssuedBooks();
            ib.setBook(book);
            ib.setStudent(student);
            ib.setIssueDate(issueDate);
            ib.setDueDate(dueDate);
            ib.setFine(0);

            book.setIssued(true);

            session.persist(ib);
            session.merge(book);

            System.out.println("Book Issued! Due Date: " + dueDate);

        } else {
            System.out.println("Book not available or invalid IDs.");
        }

        session.getTransaction().commit();
        session.close();
    }
}