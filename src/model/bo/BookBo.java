package model.bo;

import entity.BookCopyEntity;
import entity.BookEntity;
import entity.LibraryEntity;

import java.util.List;
import java.util.Set;

public class BookBo {
    private String title;
    private Set<String> authors;
    private Set<String> publishers;
    private LibraryEntity library;
    private List<? extends BookCopyEntity> bookCopies;

    public BookBo(BookEntity book, List<? extends BookCopyEntity> bookCopies) {
        title = book.getTitle();
        authors = book.getAuthors();
        publishers = book.getPublishers();
        library = book.getLibrary();
        this.bookCopies = bookCopies;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Set<String> getAuthors() {
        return authors;
    }

    public void setAuthors(Set<String> authors) {
        this.authors = authors;
    }

    public Set<String> getPublishers() {
        return publishers;
    }

    public void setPublishers(Set<String> publishers) {
        this.publishers = publishers;
    }

    public LibraryEntity getLibrary() {
        return library;
    }

    public void setLibrary(LibraryEntity library) {
        this.library = library;
    }

    public List<? extends BookCopyEntity> getBookCopies() {
        return bookCopies;
    }

    public void setBookCopies(List<BookCopyEntity> bookCopies) {
        this.bookCopies = bookCopies;
    }

    @Override
    public String toString() {
        return "BookBo{" +
                "title='" + title + '\'' +
                ", authors=" + authors +
                ", publishers=" + publishers +
                ", library=" + library +
                ", bookCopies=" + bookCopies +
                '}';
    }
}
