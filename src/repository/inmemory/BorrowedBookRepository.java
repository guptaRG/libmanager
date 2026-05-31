package repository.inmemory;

import entity.BorrowedBookEntity;
import entity.UserEntity;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BorrowedBookRepository extends AbstractInMemoryRepository<BorrowedBookEntity> {
    private final Map<UserEntity, List<BorrowedBookEntity>> borrowedBooksByUser;

    public BorrowedBookRepository() {
        super();
        borrowedBooksByUser = new HashMap<>();
    }

    @Override
    public BorrowedBookEntity save(BorrowedBookEntity entity) {
        entity = super.save(entity);
        borrowedBooksByUser.putIfAbsent(entity.getUser(), new ArrayList<>());
        borrowedBooksByUser.get(entity.getUser()).add(entity);
        return entity;
    }

    public List<BorrowedBookEntity> getAllByUser(UserEntity user) {
        return borrowedBooksByUser.getOrDefault(user, new ArrayList<>())
                .stream()
                .filter(BorrowedBookEntity::isActive)
                .toList();
    }
}
