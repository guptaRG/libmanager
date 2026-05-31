package repository.inmemory;

import entity.BookEntity;
import exception.InvalidRequestException;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class BookRepository extends AbstractInMemoryRepository<BookEntity> {
    private final Map<String, Set<BookEntity>> booksByAuthor;
    private final Map<String, Set<BookEntity>> booksByPublisher;

    public BookRepository() {
        super();
        this.booksByAuthor = new ConcurrentHashMap<>();
        this.booksByPublisher = new ConcurrentHashMap<>();
    }
    
    @Override
    public BookEntity save(BookEntity book) {
        book = super.save(book);
        populateAuthorIdx(book);
        populatePublisherIdx(book);
        return book;
    }

    @Override
    public BookEntity delete(BookEntity book) {
        book = super.delete(book);
        for (String author : book.getAuthors()) {
            booksByAuthor.getOrDefault(author, new HashSet<>()).remove(book);
        }
        for (String publisher : book.getPublishers()) {
            booksByPublisher.getOrDefault(publisher, new HashSet<>()).remove(book);
        }
        return book;
    }

    @Override
    public BookEntity update(BookEntity book) {
        BookEntity oldBook = getById(book.getId()).orElseThrow();
        book = super.update(book);
        if (!oldBook.getAuthors().equals(book.getAuthors())) {
            synchronized (oldBook) {
                for (String author : oldBook.getAuthors()) {
                    if (!booksByAuthor.containsKey(author)) {
                        throw new InvalidRequestException("The store doesn't have this book", null);
                    }
                    booksByAuthor.get(author).remove(oldBook);
                }
            }
            synchronized (book) {
                populateAuthorIdx(book);
            }
        }
        if (!oldBook.getPublishers().equals(book.getPublishers())) {
            synchronized (oldBook) {
                for (String publisher : oldBook.getPublishers()) {
                    if (!booksByPublisher.containsKey(publisher)) {
                        throw new InvalidRequestException("The store doesn't have this book", null);
                    }
                    booksByPublisher.get(publisher).remove(oldBook);
                }
            }
            synchronized (book) {
                populatePublisherIdx(book);
            }
        }
        return book;
    }

    public Set<BookEntity> getAllByAuthor(String author) {
        return booksByAuthor.getOrDefault(author, new HashSet<>());
    }

    public Set<BookEntity> getAllByPublisher(String publisher) {
        return booksByPublisher.getOrDefault(publisher, new HashSet<>());
    }

    private void populateAuthorIdx(BookEntity book) {
        book.getAuthors().forEach(author -> {
            booksByAuthor.putIfAbsent(author, new HashSet<>());
            booksByAuthor.get(author).add(book);
        });
    }

    private void populatePublisherIdx(BookEntity book) {
        book.getPublishers().forEach(publisher -> {
            booksByPublisher.putIfAbsent(publisher, new HashSet<>());
            booksByPublisher.get(publisher).add(book);
        });
    }
}
