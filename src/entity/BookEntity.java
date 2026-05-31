package entity;

import java.util.Set;

public class BookEntity extends BaseEntity implements Cloneable {
    private LibraryEntity library;
    private Set<String> authors;
    private String title;
    private Set<String> publishers;

    public BookEntity(LibraryEntity library, Set<String> authors, String title, Set<String> publishers) {
        super();
        this.library = library;
        this.authors = authors;
        this.title = title;
        this.publishers = publishers;
    }

    public Set<String> getAuthors() {
        return authors;
    }

    public BookEntity setAuthors(Set<String> authors) {
        BookEntity newBook = this.clone();
        newBook.authors = authors;
        return newBook;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Set<String> getPublishers() {
        return publishers;
    }

    public BookEntity setPublishers(Set<String> publishers) {
        BookEntity newBook = this.clone();
        newBook.publishers = publishers;
        return newBook;
    }

    public LibraryEntity getLibrary() {
        return library;
    }

    public void setLibrary(LibraryEntity library) {
        this.library = library;
    }

    @Override
    public String toString() {
        return "BookEntity{" + title + "}";
    }

    @Override
    public BookEntity clone() {
        try {
            BookEntity clone = (BookEntity) super.clone();
            // TODO: copy mutable state here, so the clone can't change the internals of the original
            return clone;
        } catch (CloneNotSupportedException e) {
            throw new AssertionError();
        }
    }
}
