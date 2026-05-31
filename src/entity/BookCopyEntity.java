package entity;

import model.enums.BorrowPeriod;

import java.util.Set;

public class BookCopyEntity extends BaseEntity implements Cloneable {
    private final BookEntity book;
    private Set<BorrowPeriod> validBorrowPeriods;
    private LibraryRackEntity rack;

    public BookCopyEntity(BookEntity book, LibraryRackEntity rack, Set<BorrowPeriod> validBorrowPeriods) {
        this.book = book;
        this.rack = rack;
        this.validBorrowPeriods = validBorrowPeriods;
    }

    public BookEntity getBook() {
        return book;
    }

    public LibraryRackEntity getRack() {
        return rack;
    }

    public BookCopyEntity setRack(LibraryRackEntity rack) throws CloneNotSupportedException {
        BookCopyEntity bc = this.clone();
        bc.rack = rack;
        return bc;
    }

    public Set<BorrowPeriod> getValidBorrowPeriods() {
        return validBorrowPeriods;
    }

    public void setValidBorrowPeriods(Set<BorrowPeriod> validBorrowPeriods) {
        this.validBorrowPeriods = validBorrowPeriods;
    }

    @Override
    public BookCopyEntity clone() {
        try {
            BookCopyEntity clone = (BookCopyEntity) super.clone();
            // TODO: copy mutable state here, so the clone can't change the internals of the original
            return clone;
        } catch (CloneNotSupportedException e) {
            throw new AssertionError();
        }
    }

    @Override
    public String toString() {
        return "BookCopyEntity{" +
                "book=" + book +
                ", validBorrowPeriods=" + validBorrowPeriods +
                ", rack=" + rack +
                '}';
    }
}
