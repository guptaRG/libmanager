package service.user;

import entity.BorrowedBookEntity;
import entity.UserEntity;
import model.request.BorrowBookRequest;
import model.request.CreateUserRequest;

import java.util.List;

public interface UserService {
    UserEntity create(CreateUserRequest createUserRequest);
    BorrowedBookEntity borrowBook(BorrowBookRequest bookRequest);
    List<BorrowedBookEntity> getBorrowedBooks(UserEntity userEntity);
}
