package model.request;

import model.enums.BorrowPeriod;
import util.StringUtil;

import java.util.List;
import java.util.Objects;
import java.util.Set;

public record AddBookRequest(String bookTitle, Set<String> bookAuthors, Set<String> bookPublishers, int numCopies,
                             List<Set<BorrowPeriod>> copiesValidBorrowPeriods) {

    public boolean isValid() {
        return StringUtil.isStringValid(bookTitle) &&
                Objects.nonNull(bookAuthors) &&
                !bookAuthors.isEmpty() &&
                Objects.nonNull(bookPublishers) &&
                !bookPublishers.isEmpty() &&
                Objects.nonNull(copiesValidBorrowPeriods) &&
                numCopies > 0 &&
                numCopies == copiesValidBorrowPeriods.size();
    }
}
