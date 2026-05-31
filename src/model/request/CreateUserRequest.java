package model.request;

import entity.UserEntity;

import java.util.Objects;

public record CreateUserRequest(String name) {

    public boolean isValid() {
        return Objects.nonNull(name) && !name.isBlank();
    }

    public UserEntity toUserEntity() {
        return new UserEntity(name);
    }
}
