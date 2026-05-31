package service.library.book;

import entity.BookCopyEntity;
import entity.BookEntity;
import entity.BorrowedBookEntity;
import entity.LibraryEntity;
import model.bo.BookBo;
import model.enums.BorrowPeriod;
import model.request.AddBookRequest;
import model.request.BorrowBookRequest;

import java.util.List;
import java.util.Set;

public interface BookService {
    BorrowedBookEntity borrow(BorrowBookRequest borrowBookRequest);
    List<BookEntity> addBooks(List<AddBookRequest> addBookRequests, LibraryEntity library);
    BookBo getByBookId(String id);
    List<BookBo> getByAuthor(String author);
    List<BookBo> getByPublisher(String author);
    BookCopyEntity deleteCopy(String bookCopyId);
    BookCopyEntity addBookCopy(BookEntity bookEntity, Set<BorrowPeriod> validBorrowPeriods);
    BorrowedBookEntity returnBook(BorrowedBookEntity entity);
}
