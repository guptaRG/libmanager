package service.library.book;

import entity.*;
import exception.AddBookException;
import exception.BorrowBookException;
import exception.InvalidAllocationException;
import exception.InvalidRequestException;
import model.bo.BookBo;
import model.enums.BorrowPeriod;
import model.enums.BorrowedBookStatus;
import model.request.AddBookRequest;
import model.request.BorrowBookRequest;
import repository.inmemory.BookCopyRepository;
import repository.inmemory.BookRepository;
import repository.inmemory.BorrowedBookRepository;
import service.library.LibraryService;
import util.StringUtil;

import java.util.*;

public class BookServiceImplV1 implements BookService {
    private final BookRepository bookRepository;
    private final BookCopyRepository bookCopyRepository;
    private final BorrowedBookRepository borrowedBookRepository;
    private final LibraryService libraryService;

    public BookServiceImplV1(BookRepository bookRepository, BookCopyRepository bookCopyRepository,
                             BorrowedBookRepository borrowedBookRepository, LibraryService libraryService) {
        this.bookRepository = bookRepository;
        this.bookCopyRepository = bookCopyRepository;
        this.borrowedBookRepository = borrowedBookRepository;
        this.libraryService = libraryService;
    }

    @Override
    public BorrowedBookEntity borrow(BorrowBookRequest borrowBookRequest) {
        if (!borrowBookRequest.isValid()) {
            throw new InvalidRequestException("Invalid borrow book request", null);
        }
        BookCopyEntity bookCopy;
        if (StringUtil.isStringValid(borrowBookRequest.bookId())) {
            BookEntity book = bookRepository.getById(borrowBookRequest.bookId()).orElseThrow();
            bookCopy = bookCopyRepository.getBookCopiesByPeriodOrderByRack(book, borrowBookRequest.borrowPeriod())
                    .stream()
                    .findFirst()
                    .orElseThrow();
        } else {
            bookCopy = bookCopyRepository.getById(borrowBookRequest.bookCopyId()).orElseThrow();
            if (Objects.isNull(bookCopy.getRack())) {
                throw new InvalidRequestException("Book copy is not in the library", null);
            }
        }
        if (!bookCopy.getValidBorrowPeriods().contains(borrowBookRequest.borrowPeriod())) {
            throw new InvalidRequestException("Invalid borrow period for this book copy", null);
        }
        synchronized (bookCopy) {
            LibraryRackEntity currentRack = bookCopy.getRack();
            try {
                bookCopy = bookCopy.setRack(null);
                bookCopy = bookCopyRepository.update(bookCopy);
            } catch (CloneNotSupportedException e) {
                throw new BorrowBookException(e.getMessage(), e);
            }
            try {
                return borrowedBookRepository.save(new BorrowedBookEntity(bookCopy, borrowBookRequest.user(),
                        borrowBookRequest.borrowPeriod().apply(new Date())));
            } catch (Exception e) {
                try {
                    bookCopy.setRack(currentRack);
                    bookCopyRepository.update(bookCopy);
                } catch (CloneNotSupportedException e1) {
                    throw new BorrowBookException(e1.getMessage(), e1);
                }
                throw new BorrowBookException("Failed to complete borrowing the requested book: " + e.getMessage(), e);
            }
        }
    }

    @Override
    public List<BookEntity> addBooks(List<AddBookRequest> addBookRequests, LibraryEntity library) {
        addBookRequests.forEach(addBookRequest -> {
            if (!addBookRequest.isValid()) {
                throw new InvalidRequestException("Invalid add book request", null);
            }
        });
        Map<BookEntity, Integer> bookCopyCountsMap = new HashMap<>();
        Map<BookEntity, List<Set<BorrowPeriod>>> bookValidBorrowPeriodsMap = new HashMap<>();
        List<BookEntity> books = new ArrayList<>();
        for (AddBookRequest addBookRequest : addBookRequests) {
            BookEntity book = new BookEntity(library, addBookRequest.bookAuthors(), addBookRequest.bookTitle(),
                    addBookRequest.bookPublishers());
            books.add(book);
            bookCopyCountsMap.put(book, addBookRequest.numCopies());
            bookValidBorrowPeriodsMap.put(book, addBookRequest.copiesValidBorrowPeriods());
        }
        Map<BookEntity, List<LibraryRackEntity>> rackAllocations = libraryService.allocateRacks(library,
                bookCopyCountsMap);
        List<BookCopyEntity> bookCopies = new ArrayList<>();
        for (Map.Entry<BookEntity, List<LibraryRackEntity>> mapEntry : rackAllocations.entrySet()) {
            int mapEntryValueSize = mapEntry.getValue().size();
            if (mapEntryValueSize != bookCopyCountsMap.get(mapEntry.getKey())) {
                throw new InvalidAllocationException("Invalid book rack allocations", null);
            }
            for (int i = 0; i < mapEntryValueSize; i++) {
                bookCopies.add(new BookCopyEntity(mapEntry.getKey(), mapEntry.getValue().get(i),
                        bookValidBorrowPeriodsMap.get(mapEntry.getKey()).get(i)));
            }
        }
        books = bookRepository.saveAll(books);
        try {
            bookCopyRepository.saveAll(bookCopies);
            return books;
        } catch (Exception e) {
            books.forEach(bookRepository::delete);
            throw new AddBookException(e.getMessage(), e);
        }
    }

    @Override
    public BookBo getByBookId(String id) {
        BookEntity book = bookRepository.getById(id).orElseThrow(() ->
                new InvalidRequestException("Book with id " + id + " not found", null));
        return new BookBo(book, bookCopyRepository.getBookCopies(book));
    }

    @Override
    public List<BookBo> getByAuthor(String author) {
        return bookRepository.getAllByAuthor(author)
                .stream()
                .map(book -> new BookBo(book, bookCopyRepository.getBookCopies(book)))
                .toList();
    }

    @Override
    public List<BookBo> getByPublisher(String publisher) {
        return bookRepository.getAllByPublisher(publisher)
                .stream()
                .map(book -> new BookBo(book, bookCopyRepository.getBookCopies(book)))
                .toList();
    }

    @Override
    public BookCopyEntity deleteCopy(String bookCopyId) {
        BookCopyEntity entity = bookCopyRepository.getById(bookCopyId).orElseThrow();
        if (Objects.isNull(entity.getRack())) {
            throw new InvalidRequestException("Book copy with id " + bookCopyId + " not found in library", null);
        }
        entity = bookCopyRepository.delete(entity);
        if (bookCopyRepository.getBookCopies(entity.getBook()).isEmpty()) {
            bookRepository.delete(entity.getBook());
        }
        return entity;
    }

    @Override
    public BookCopyEntity addBookCopy(BookEntity bookEntity, Set<BorrowPeriod> validBorrowPeriods) {
        Map<BookEntity, List<LibraryRackEntity>> rackAllocations = libraryService.allocateRacks(bookEntity.getLibrary(),
                Map.of(bookEntity, 1));
        if (rackAllocations.get(bookEntity).isEmpty()) {
            throw new AddBookException("Failed to allocate a rack to add book copy", null);
        }
        return bookCopyRepository.save(new BookCopyEntity(bookEntity,
                rackAllocations.get(bookEntity).get(0), validBorrowPeriods));
    }

    @Override
    public BorrowedBookEntity returnBook(BorrowedBookEntity entity) {
        BorrowedBookStatus nextStatus = BorrowedBookStatus.RETURNED;
        BorrowedBookStatus currentStatus = entity.getStatus();
        if (new Date().after(entity.getReturnDate())) {
            nextStatus = BorrowedBookStatus.DEFAULTED;
            entity.setRemarks("Late return");
        }
        if (!BorrowedBookStatus.isValidStatusUpdate(currentStatus, nextStatus)) {
            throw new InvalidRequestException("Return is not allowed", null);
        }
        entity.setStatus(nextStatus);
        entity = borrowedBookRepository.update(entity);
        Map<BookEntity, List<LibraryRackEntity>> rackAllocations = libraryService.allocateRacks(entity
                        .getBookCopy()
                        .getBook()
                        .getLibrary(), Map.of(entity.getBookCopy().getBook(), 1));
        if (rackAllocations.get(entity.getBookCopy().getBook()).isEmpty()) {
            throw new AddBookException("Failed to allocate a rack to add book copy", null);
        }
        try {
            bookCopyRepository.update(entity
                    .getBookCopy()
                    .setRack(rackAllocations.get(entity.getBookCopy().getBook()).get(0)));
            return entity;
        } catch (CloneNotSupportedException cle) {
            entity.setStatus(currentStatus);
            borrowedBookRepository.update(entity);
            throw new AddBookException("Failed to set book copy in a rack", cle);
        }
    }
}
