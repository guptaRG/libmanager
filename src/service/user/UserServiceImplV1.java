package service.user;

import constants.IntegerConstants;
import entity.BorrowedBookEntity;
import entity.UserEntity;
import exception.InvalidRequestException;
import model.enums.BorrowedBookStatus;
import model.request.BorrowBookRequest;
import model.request.CreateUserRequest;
import repository.inmemory.BorrowedBookRepository;
import repository.inmemory.UserRepository;
import service.library.book.BookService;

import java.util.List;

public class UserServiceImplV1 implements UserService {
    private final UserRepository userRepository;
    private final BookService bookService;
    private final BorrowedBookRepository borrowedBookRepository;

    public UserServiceImplV1(UserRepository userRepository, BookService bookService,
                             BorrowedBookRepository borrowedBookRepository) {
        this.userRepository = userRepository;
        this.bookService = bookService;
        this.borrowedBookRepository = borrowedBookRepository;
    }

    @Override
    public UserEntity create(CreateUserRequest createUserRequest) {
        if (!createUserRequest.isValid()) {
            throw new InvalidRequestException("Invalid create user request", null);
        }
        return userRepository.save(createUserRequest.toUserEntity());
    }

    @Override
    public BorrowedBookEntity borrowBook(BorrowBookRequest bookRequest) {
        if (!bookRequest.isValid()) {
            throw new InvalidRequestException("Invalid borrow book request", null);
        }
        int borrowedBooks = (int) borrowedBookRepository.getAllByUser(bookRequest.user())
                .stream()
                .filter(borrowedBook -> borrowedBook.getStatus() == BorrowedBookStatus.BORROWED ||
                        borrowedBook.getStatus() == BorrowedBookStatus.PAST_DUE)
                .count();
        if (borrowedBooks >= IntegerConstants.MAX_BORROWED_COUNT) {
            throw new InvalidRequestException("The user has already borrowed max books allowed", null);
        }
        return bookService.borrow(bookRequest);
    }

    @Override
    public List<BorrowedBookEntity> getBorrowedBooks(UserEntity userEntity) {
        return borrowedBookRepository.getAllByUser(userEntity);
    }
}
