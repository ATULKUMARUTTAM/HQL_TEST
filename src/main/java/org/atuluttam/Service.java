package org.atuluttam;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.query.Query;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

public class Service
{
    //Get all students
    public static List<Student> getAllStudents(SessionFactory sessionFactory)
    {
        Session s = sessionFactory.openSession();
        Query q = s.createQuery("from Student");
        List<Student> students = q.list();
        s.close();
        return students;
    }


    //get all issued books
    public static List<IssuedBooks> getallIssuedBooks(SessionFactory sessionFactory)
    {
        Session s = sessionFactory.openSession();
        Query q = s.createQuery("from IssuedBooks");
        List<IssuedBooks> issuedBooks = q.list();
        s.close();
        return issuedBooks;
    }
    // get all avaliable books like SELECT * FROM book WHERE issued = false;
    public static List<Book> getallAvailableBooks(SessionFactory sf)
    {
        Session s = sf.openSession();
        Query q = s.createQuery("from Book where issued = false");
        List<Book> availableBooks = q.list();
        s.close();
        return availableBooks;
    }

    //Get all books issued to a student
    public static List<IssuedBooks> getBooksIssuedToStudent(SessionFactory sf, int studentId)
    {
        Session s = sf.openSession();
        Query  q = s.createQuery("from IssuedBooks where student.id = :studentId");
        q.setParameter("studentId", studentId);
        List<IssuedBooks> issuedBooks = q.list();
        s.close();
        return issuedBooks;
    }

    //Join Query (Student and Book)  //s.issuedBooks → collection of issued books for a student
    //b.title → title of the book in the issuedBooks collection
    //ib.book → actual book entity
    //Student → IssuedBooks → Book
    public static List<Object[]> getStudentBookDetails(SessionFactory sf)
    {
        Session s = sf.openSession();
        Query q = s.createQuery("select s.name, b.title " +
                "from Student s " +
                "join s.issuedBooks ib " +
                "join ib.book b");
        List<Object[]> results = q.list();
        s.close();
        return results;
    }

    //Get Books by author name
    //Many-to-Many Join
    //Equivalent SQL:
    // SELECT b.*
    //FROM book b
    //JOIN book_author ba ON b.id = ba.book_id
    //JOIN author a ON a.id = ba.author_id
    //WHERE a.name = ?
    public static List<Book> getBooksByAuthorName(SessionFactory sf, String authorName)
    {
        Session s = sf.openSession();
        Query q = s.createQuery("select b " +
                "from Book b " +
                "join b.authors a " +
                "where a.name = :authorName");
        q.setParameter("authorName", authorName);
        List<Book> books = q.list();
        s.close();
        return books;
    }
    //get total number of books

    public static Long getTotalBooks(SessionFactory sf) {
        Session s = sf.openSession();
        Query<Long> q = s.createQuery("select count(b) from Book b", Long.class);
        Long count = q.uniqueResult();
        s.close();
        return count;
    }

    //Total Issued Books Count
    public static Long getTotalIssuedBooks(SessionFactory sf) {
        Session s = sf.openSession();
        Query<Long> q = s.createQuery("select count(ib) from IssuedBooks ib", Long.class);
        Long count = q.uniqueResult();
        s.close();
        return count;
    }


//Fine Calculation Logic (Core)
    public static double calculateFine(LocalDate dueDate, LocalDate returnDate) {
        if (returnDate == null || dueDate == null)
            return 0;

        long daysLate = ChronoUnit.DAYS.between(dueDate, returnDate);

        if (daysLate > 0) {
            return daysLate * 10.0;
        }
        return 0.0;
    }
    //Total Fine Collected

    public static Double getTotalFineCollected(SessionFactory sf) {
        Session s = sf.openSession();
        Query<Double> q = s.createQuery("select sum(ib.fine) from IssuedBooks ib", Double.class);
        Double totalFine = q.uniqueResult();
        s.close();
        return totalFine != null ? totalFine : 0.0;
    }

    //Students Who Have Issued More Than 1 Book
    public static List<Student> getStudentsWithMultipleBooks(SessionFactory sf) {
        Session s = sf.openSession();
        Query<Student> q = s.createQuery("select ib.student from IssuedBooks ib group by ib.student having count(ib) > 1", Student.class);
        List<Student> students = q.list();
        s.close();
        return students;
    }
    //Books Not Issued Yet (Using Subquery)


    public static List<Book> getBooksNotIssued(SessionFactory sf) {
        Session s = sf.openSession();
        Query<Book> q = s.createQuery("from Book b where b.issued = false", Book.class);
        List<Book> books = q.list();
        s.close();
        return books;
    }
    //Latest Issued Books
    public static List<IssuedBooks> getLatestIssuedBooks(SessionFactory sf, int limit) {
        Session s = sf.openSession();
        Query<IssuedBooks> q = s.createQuery("from IssuedBooks order by issueDate desc", IssuedBooks.class);
        q.setMaxResults(limit);
        List<IssuedBooks> issuedBooks = q.list();
        s.close();
        return issuedBooks;
    }

    //Books with Their Authors (JOIN FETCH)
    public static List<Book> getBooksWithAuthors(SessionFactory sf) {
        Session s = sf.openSession();
        Query<Book> q = s.createQuery("select distinct b from Book b join fetch b.authors", Book.class);
        List<Book> books = q.list();
        s.close();
        return books;
    }

    //Students with Issued Books (JOIN FETCH)
    public static List<Student> getStudentsWithIssuedBooks(SessionFactory sf) {
        Session s = sf.openSession();
        Query<Student> q = s.createQuery("select distinct s from Student s join fetch s.issuedBooks", Student.class);
        List<Student> students = q.list();
        s.close();
        return students;
    }

    //Books Issued Between Two Dates
    public static List<IssuedBooks> getBooksIssuedBetweenDates(SessionFactory sf, LocalDate startDate, LocalDate endDate) {
        Session s = sf.openSession();
        Query<IssuedBooks> q = s.createQuery("from IssuedBooks where issueDate between :startDate and :endDate", IssuedBooks.class);
        q.setParameter("startDate", startDate);
        q.setParameter("endDate", endDate);
        List<IssuedBooks> issuedBooks = q.list();
        s.close();
        return issuedBooks;
    }

    //Average Fine per Student
    public static Double getAverageFinePerStudent(SessionFactory sf) {
        Session s = sf.openSession();
        Query<Double> q = s.createQuery("select avg(ib.fine) from IssuedBooks ib", Double.class);
        Double averageFine = q.uniqueResult();
        s.close();
        return averageFine != null ? averageFine : 0.0;
    }

    //Top Student (Max Fine Paid)
    public static Student getTopStudentByFine(SessionFactory sf) {
        Session s = sf.openSession();
        Query<Student> q = s.createQuery("select ib.student from IssuedBooks ib group by ib.student order by sum(ib.fine) desc", Student.class);
        q.setMaxResults(1);
        Student topStudent = q.uniqueResult();
        s.close();
        return topStudent;
    }

    //Count Books per Author
    public static List<Object[]> countBooksPerAuthor(SessionFactory sf) {
        Session s = sf.openSession();
        Query<Object[]> q = s.createQuery("select a.name, count(b) from Author a join a.books b group by a.name", Object[].class);
        List<Object[]> results = q.list();
        s.close();
        return results;
    }


    //Pagination Example of List of Books
    public static List<Book> getBooksWithPagination(SessionFactory sf, int pageNumber, int pageSize) {
        Session s = sf.openSession();
        Query<Book> q = s.createQuery("from Book", Book.class);
        q.setFirstResult((pageNumber - 1) * pageSize);
        q.setMaxResults(pageSize);
        List<Book> books = q.list();
        s.close();
        return books;
    }


    //Books Issued to Specific Course Students
    public static List<IssuedBooks> getBooksIssuedToCourseStudents(SessionFactory sf, String course) {
        Session s = sf.openSession();
        Query<IssuedBooks> q = s.createQuery("from IssuedBooks ib where ib.student.course = :course", IssuedBooks.class);
        q.setParameter("course", course);
        List<IssuedBooks> issuedBooks = q.list();
        s.close();
        return issuedBooks;
    }

    public static void returnBook(SessionFactory sf, int issuedBookId) {
        Session s = sf.openSession();
        s.beginTransaction();

        IssuedBooks ib = s.find(IssuedBooks.class, issuedBookId);

        if (ib != null) {
            LocalDate returnDate = LocalDate.now();
            ib.setReturnDate(returnDate);

            double fine = calculateFine(ib.getDueDate(), returnDate);
            ib.setFine(fine);

            // update book availability
            Book book = ib.getBook();
            book.setIssued(false);

            s.merge(ib);
            s.merge(book);

            System.out.println("Returned. Fine = ₹" + fine);
        }

        s.getTransaction().commit();
        s.close();
    }
}
