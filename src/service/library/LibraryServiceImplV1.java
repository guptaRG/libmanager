package service.library;

import entity.BookEntity;
import entity.LibraryEntity;
import entity.LibraryRackEntity;
import exception.InvalidRequestException;
import model.request.CreateLibraryRequest;
import repository.inmemory.BookCopyRepository;
import repository.inmemory.LibraryRackRepository;
import repository.inmemory.LibraryRepository;

import java.util.*;

public class LibraryServiceImplV1 implements LibraryService {
    private final LibraryRepository libraryRepository;
    private final LibraryRackRepository libraryRackRepository;
    private final BookCopyRepository bookCopyRepository;

    public LibraryServiceImplV1(LibraryRepository libraryRepository, LibraryRackRepository libraryRackRepository,
                                BookCopyRepository bookCopyRepository) {
        this.libraryRepository = libraryRepository;
        this.libraryRackRepository = libraryRackRepository;
        this.bookCopyRepository = bookCopyRepository;
    }

    @Override
    public LibraryEntity create(CreateLibraryRequest request) {
        if (!request.isValid()) {
            throw new InvalidRequestException("Invalid create library request", null);
        }
        LibraryEntity library = libraryRepository.save(new LibraryEntity(request.name(), request.addr()));
        List<LibraryRackEntity> libRacks = new ArrayList<>();
        request.racks().forEach((key, val) -> libRacks.add(new LibraryRackEntity(key, val, library)));
        libraryRackRepository.saveAll(libRacks);
        return library;
    }

    @Override
    public Map<BookEntity, List<LibraryRackEntity>> allocateRacks(LibraryEntity library,
                                                                  Map<BookEntity, Integer> bookCopyCounts) {
        if (Objects.isNull(library) || Objects.isNull(bookCopyCounts) || bookCopyCounts.isEmpty()) {
            throw new IllegalArgumentException("Invalid library or book copy counts");
        }
        List<LibraryRackEntity> racks = libraryRackRepository.getAllByLibrary(library);
        Map<LibraryRackEntity, Integer> rackAvailability = new HashMap<>();
        for (LibraryRackEntity rack : racks) {
            int availability = rack.getCapacity() - bookCopyRepository.getAllByRack(rack).size();
            if (availability > 0) {
                rackAvailability.put(rack, availability);
            }
        }
        if (rackAvailability.size() <
                bookCopyCounts.values().stream().mapToInt(Integer::intValue).max().orElseThrow()) {
            throw new InvalidRequestException("Not enough available racks for multiple book copies", null);
        }
        if (rackAvailability.values().stream().mapToInt(Integer::intValue).sum() <
                bookCopyCounts.values().stream().mapToInt(Integer::intValue).sum()) {
            throw new InvalidRequestException("Not enough available rack capacity", null);
        }
        Map<BookEntity, List<LibraryRackEntity>> allocation = new HashMap<>();
        List<BookEntity> books = bookCopyCounts.keySet()
                .stream()
                .sorted(Comparator.comparingInt(book -> -bookCopyCounts.get(book)))
                .toList();
        int booksSize = books.size();
        List<LibraryRackEntity> sortedRacks = rackAvailability.keySet()
                .stream()
                .sorted(Comparator.comparingInt(libraryRack -> -rackAvailability.get(libraryRack)))
                .toList();
        Map<BookEntity, Integer> tempBookCopyCounts = new HashMap<>(bookCopyCounts);
        for (LibraryRackEntity rack : sortedRacks) {
            int rackAvailableCapacity = rackAvailability.get(rack);
            int skippedBookCount = 0;
            for (int i = 0, j = 0; j < rackAvailableCapacity && i < booksSize; i++) {
                BookEntity book = books.get(i);
                if (tempBookCopyCounts.get(book) == 0) {
                    skippedBookCount++;
                    continue;
                }
                allocation.putIfAbsent(book, new ArrayList<>());
                allocation.get(book).add(rack);
                tempBookCopyCounts.put(book, tempBookCopyCounts.get(book) - 1);
                j++;
            }
            if (skippedBookCount == booksSize) {
                break;
            }
        }
        return allocation;
    }
}
