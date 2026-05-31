package model.request;

import entity.UserEntity;
import model.enums.BorrowPeriod;
import util.StringUtil;

import java.util.Objects;

public record BorrowBookRequest(UserEntity user, String bookId, String bookCopyId, BorrowPeriod borrowPeriod) {

    public boolean isValid() {
        return Objects.nonNull(user) &&
                (StringUtil.isStringValid(bookId) || StringUtil.isStringValid(bookCopyId)) &&
                !(StringUtil.isStringValid(bookId) && StringUtil.isStringValid(bookCopyId));
    }
}
