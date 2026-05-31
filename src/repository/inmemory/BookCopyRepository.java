package repository.inmemory;

import entity.BookCopyEntity;
import entity.BookEntity;
import entity.LibraryRackEntity;
import exception.EntityNotFoundException;
import model.enums.BorrowPeriod;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class BookCopyRepository extends AbstractInMemoryRepository<BookCopyEntity> {
    private final Map<BookEntity, Map<BorrowPeriod, Set<String>>> bookCopies;
    private final Map<LibraryRackEntity, Set<String>> bookCopiesByRack;

    public BookCopyRepository() {
        super();
        this.bookCopies = new ConcurrentHashMap<>();
        bookCopiesByRack = new ConcurrentHashMap<>();
    }

    @Override
    public BookCopyEntity save(BookCopyEntity bookCopyEntity) {
        bookCopyEntity = super.save(bookCopyEntity);
        bookCopies.putIfAbsent(bookCopyEntity.getBook(), new EnumMap<>(BorrowPeriod.class));
        for (BorrowPeriod period : bookCopyEntity.getValidBorrowPeriods()) {
            bookCopies.get(bookCopyEntity.getBook()).putIfAbsent(period, new HashSet<>());
            bookCopies.get(bookCopyEntity.getBook()).get(period).add(bookCopyEntity.getId());
        }
        if (Objects.nonNull(bookCopyEntity.getRack())) {
            bookCopiesByRack.putIfAbsent(bookCopyEntity.getRack(), new HashSet<>());
            bookCopiesByRack.get(bookCopyEntity.getRack()).add(bookCopyEntity.getId());
        }
        return bookCopyEntity;
    }

    @Override
    public BookCopyEntity delete(BookCopyEntity bookCopyEntity) {
        if (!bookCopies.containsKey(bookCopyEntity.getBook()) ||
                !bookCopiesByRack.containsKey(bookCopyEntity.getRack()) ||
                !bookCopiesByRack.get(bookCopyEntity.getRack()).contains(bookCopyEntity.getId())) {
            throw new EntityNotFoundException(BookCopyEntity.class, null);
        }
        for (BorrowPeriod period : bookCopyEntity.getValidBorrowPeriods()) {
            if (!bookCopies.get(bookCopyEntity.getBook()).containsKey(period) ||
                    !bookCopies.get(bookCopyEntity.getBook()).get(period).contains(bookCopyEntity.getId())) {
                throw new EntityNotFoundException(BookCopyEntity.class, null);
            }
        }
        bookCopyEntity = super.delete(bookCopyEntity);
        for (BorrowPeriod validBorrowPeriod : bookCopyEntity.getValidBorrowPeriods()) {
            bookCopies.get(bookCopyEntity.getBook()).get(validBorrowPeriod).remove(bookCopyEntity.getId());
        }
        bookCopiesByRack.get(bookCopyEntity.getRack()).remove(bookCopyEntity.getId());
        return bookCopyEntity;
    }

    @Override
    public BookCopyEntity update(BookCopyEntity bookCopyEntity) {
        BookCopyEntity old = getById(bookCopyEntity.getId()).orElseThrow();
        if ((Objects.nonNull(old.getRack()) && !bookCopiesByRack.containsKey(old.getRack())) ||
                !bookCopies.containsKey(old.getBook())) {
            throw new EntityNotFoundException(LibraryRackEntity.class, null);
        }
        for (BorrowPeriod period : old.getValidBorrowPeriods()) {
            if (!bookCopies.get(old.getBook()).containsKey(period) ||
                    !bookCopies.get(old.getBook()).get(period).contains(old.getId())) {
                throw new EntityNotFoundException(BookCopyEntity.class, null);
            }
        }
        bookCopyEntity = super.update(bookCopyEntity);
        if (!bookCopyEntity.getValidBorrowPeriods().equals(old.getValidBorrowPeriods())) {
            for (BorrowPeriod validBorrowPeriod : old.getValidBorrowPeriods()) {
                bookCopies.get(old.getBook()).get(validBorrowPeriod).remove(old.getId());
            }
        }
        for (BorrowPeriod validBorrowPeriod : bookCopyEntity.getValidBorrowPeriods()) {
            bookCopies.get(bookCopyEntity.getBook()).putIfAbsent(validBorrowPeriod,  new HashSet<>());
            bookCopies.get(bookCopyEntity.getBook()).get(validBorrowPeriod).add(bookCopyEntity.getId());
        }
        if (!Objects.equals(old.getRack(), bookCopyEntity.getRack())) {
            if (Objects.nonNull(old.getRack())) {
                bookCopiesByRack.get(old.getRack()).remove(old.getId());
            }
        }
        if (Objects.nonNull(bookCopyEntity.getRack())) {
            bookCopiesByRack.putIfAbsent(bookCopyEntity.getRack(), new HashSet<>());
            bookCopiesByRack.get(bookCopyEntity.getRack()).add(bookCopyEntity.getId());
        }
        return bookCopyEntity;
    }

    public List<? extends BookCopyEntity> getBookCopies(BookEntity book) {
        return bookCopies.getOrDefault(book, new EnumMap<>(BorrowPeriod.class))
                .values()
                .stream()
                .flatMap(Collection::stream)
                .distinct()
                .map(id -> getById(id).orElseThrow())
                .filter(a -> Objects.nonNull(a.getRack()))
                .toList();
    }

    public List<BookCopyEntity> getBookCopiesByPeriodOrderByRack(BookEntity book, BorrowPeriod period) {
        return bookCopies.getOrDefault(book, new EnumMap<>(BorrowPeriod.class))
                .getOrDefault(period, new HashSet<>())
                .stream()
                .map(id -> getById(id).orElseThrow())
                .filter(a -> Objects.nonNull(a.getRack()))
                .sorted(Comparator.comparing(BookCopyEntity::getRack))
                .toList();
    }

    public List<BookCopyEntity> getAllByRack(LibraryRackEntity libraryRack) {
        return bookCopiesByRack.getOrDefault(libraryRack, new HashSet<>()).stream().map(id -> getById(id).orElseThrow()).toList();
    }
}
