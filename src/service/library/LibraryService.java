package service.library;

import entity.BookEntity;
import entity.LibraryEntity;
import entity.LibraryRackEntity;
import model.request.CreateLibraryRequest;

import java.util.List;
import java.util.Map;

public interface LibraryService {
    LibraryEntity create(CreateLibraryRequest request);
    Map<BookEntity, List<LibraryRackEntity>> allocateRacks(LibraryEntity library,
                                                           Map<BookEntity, Integer> bookCopyCounts);
}
