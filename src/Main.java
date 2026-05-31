import entity.BookEntity;
import entity.BorrowedBookEntity;
import entity.LibraryEntity;
import entity.UserEntity;
import model.enums.BorrowPeriod;
import model.request.AddBookRequest;
import model.request.BorrowBookRequest;
import model.request.CreateLibraryRequest;
import model.request.CreateUserRequest;
import repository.inmemory.*;
import service.library.LibraryService;
import service.library.LibraryServiceImplV1;
import service.library.book.BookService;
import service.library.book.BookServiceImplV1;
import service.user.UserService;
import service.user.UserServiceImplV1;

import java.util.List;
import java.util.Map;
import java.util.Set;

public class Main {
    public static void main(String[] args) {
//        try {
            // Repository init
            BookRepository bookRepository = new BookRepository();
            LibraryRackRepository libraryRackRepository = new LibraryRackRepository();
            LibraryRepository libraryRepository = new LibraryRepository();
            BorrowedBookRepository borrowedBookRepository = new BorrowedBookRepository();
            BookCopyRepository bookCopyRepository = new BookCopyRepository();
            UserRepository userRepository = new UserRepository();

            // Service init
            LibraryService libService = new LibraryServiceImplV1(libraryRepository, libraryRackRepository,
                    bookCopyRepository);
            BookService bookService = new BookServiceImplV1(bookRepository, bookCopyRepository, borrowedBookRepository,
                    libService);
            UserService userService = new UserServiceImplV1(userRepository, bookService, borrowedBookRepository);

            // Entity init
            LibraryEntity libEntity = libService.create(new CreateLibraryRequest("Lib1", "Bengaluru",
                    Map.of(1, 1, 2, 2, 3, 1, 4, 3, 5, 2, 6, 2, 7, 3, 8, 1, 9, 1, 10, 1)));
            AddBookRequest book1Request = new AddBookRequest("book1", Set.of("author1", "author2"),
                    Set.of("publisher1"), 3, List.of(Set.of(BorrowPeriod.ONE_MONTH),
                    Set.of(BorrowPeriod.ONE_MONTH, BorrowPeriod.ONE_WEEK), Set.of(BorrowPeriod.ONE_WEEK)));
            AddBookRequest book2Request = new AddBookRequest("book2", Set.of("author2", "author3"),
                    Set.of("publisher2", "publisher3"), 7, List.of(Set.of(BorrowPeriod.THREE_MONTHS),
                    Set.of(BorrowPeriod.TWO_WEEKS), Set.of(BorrowPeriod.ONE_MONTH),
                    Set.of(BorrowPeriod.ONE_MONTH, BorrowPeriod.THREE_MONTHS), Set.of(BorrowPeriod.THREE_MONTHS),
                    Set.of(BorrowPeriod.ONE_MONTH), Set.of(BorrowPeriod.ONE_WEEK)));
            AddBookRequest book3Request = new AddBookRequest("book3", Set.of("author2"), Set.of("publisher2"), 3,
                    List.of(Set.of(BorrowPeriod.TWO_WEEKS), Set.of(BorrowPeriod.TWO_WEEKS),
                            Set.of(BorrowPeriod.ONE_WEEK, BorrowPeriod.TWO_WEEKS)));
            List<BookEntity> books = bookService.addBooks(List.of(book1Request, book2Request, book3Request), libEntity);
            UserEntity user1 = userService.create(new CreateUserRequest("user1"));

            System.out.println(bookService.getByBookId(books.get(0).getId()));
            System.out.println(bookService.getByBookId(books.get(2).getId()));
            System.out.println(bookService.getByAuthor("author2"));
            System.out.println(bookService.getByAuthor("author3"));

            System.out.println(bookService.deleteCopy(bookService
                    .getByBookId(books.get(0).getId())
                    .getBookCopies()
                    .get(2)
                    .getId()));
            System.out.println(bookService.deleteCopy(bookService
                    .getByBookId(books.get(2).getId())
                    .getBookCopies()
                    .get(2)
                    .getId()));
            System.out.println(bookService.addBookCopy(books.get(2), Set.of(BorrowPeriod.THREE_MONTHS,
                    BorrowPeriod.ONE_WEEK, BorrowPeriod.TWO_WEEKS)));
            System.out.println(bookService.getByBookId(books.get(1).getId()));
            System.out.println(userService.getBorrowedBooks(user1));
            BorrowedBookEntity borrow1 = userService.borrowBook(new BorrowBookRequest(user1, books.get(0).getId(), null,
                    BorrowPeriod.ONE_WEEK));
//            BorrowedBookEntity borrow2 = userService.borrowBook(new BorrowBookRequest(user1, books.get(0).getId(), null,
//                    BorrowPeriod.TWO_WEEKS));
//            System.out.println(userService.borrowBook(new BorrowBookRequest(user1, books.get(0).getId(), null,
//                    BorrowPeriod.THREE_WEEKS)));
            System.out.println(userService.borrowBook(new BorrowBookRequest(user1, books.get(0).getId(), null,
                    BorrowPeriod.ONE_WEEK)));
            System.out.println(bookService.getByBookId(books.get(0).getId()));
            System.out.println(bookService.getByAuthor("author1"));
//            System.out.println(userService.borrowBook(new BorrowBookRequest(user1, "abc", null,
//                    BorrowPeriod.ONE_MONTH)));
            System.out.println(userService.borrowBook(new BorrowBookRequest(user1, books.get(1).getId(), null,
                    BorrowPeriod.ONE_WEEK)));
            System.out.println(userService.borrowBook(new BorrowBookRequest(user1, books.get(1).getId(), null,
                    BorrowPeriod.ONE_MONTH)));
            System.out.println(userService.borrowBook(new BorrowBookRequest(user1, books.get(1).getId(), null,
                    BorrowPeriod.THREE_MONTHS)));

            System.out.println(userService.getBorrowedBooks(user1));
            System.out.println(bookService.returnBook(borrow1));
//            System.out.println(bookService.returnBook(borrow2));
//            System.out.println(userService.borrowBook(new BorrowBookRequest(user1, null, borrow1.getBookCopy().getId(),
//                    BorrowPeriod.THREE_WEEKS)));
//            System.out.println(userService.borrowBook(new BorrowBookRequest(user1, null, borrow1.getBookCopy().getId(),
//                    BorrowPeriod.THREE_WEEKS)));

//        } catch (Exception e) {
//            System.out.printf("Failed: %s\n", e.getMessage());
//        }
    }
}
