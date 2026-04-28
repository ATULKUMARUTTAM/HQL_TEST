package org.atuluttam;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
public class Book
{
    @Id
    public int id;
    public String title;

    public boolean isIssued;

    @ManyToMany
    @JoinTable(name = "book_author",
        joinColumns = @JoinColumn(name = "book_id"),
        inverseJoinColumns = @JoinColumn(name = "author_id"))
    public List<Author> authors = new ArrayList<>();

    @OneToOne(mappedBy = "book", cascade = CascadeType.ALL)
    public IssuedBooks issuedBook;

    public boolean isIssued() {
        return isIssued;
    }


    public void setIssued(boolean issued) {
        isIssued = issued;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Book() {
    }

    public Book(String title, boolean isIssued)
    {
        this.title = title;
        this.isIssued = isIssued;
    }

    @Override
    public String toString() {
        return "Book{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", isIssued=" + isIssued +
                ", issuedBook=" + issuedBook +
                '}';
    }
}
