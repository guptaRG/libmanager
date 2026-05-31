package entity;

import model.enums.BorrowedBookStatus;

import java.util.Date;

public class BorrowedBookEntity extends BaseEntity {
    private final BookCopyEntity bookCopy;
    private final UserEntity user;
    private final Date returnDate;
    private BorrowedBookStatus status;
    private String remarks;
    private int finePaise;

    public BorrowedBookEntity(BookCopyEntity bookCopy, UserEntity user, Date returnDate) {
        this.bookCopy = bookCopy;
        this.user = user;
        this.returnDate = returnDate;
        this.status = BorrowedBookStatus.BORROWED;
    }

    public BookCopyEntity getBookCopy() {
        return bookCopy;
    }

    public UserEntity getUser() {
        return user;
    }

    public Date getReturnDate() {
        return returnDate;
    }

    public BorrowedBookStatus getStatus() {
        return status;
    }

    public void setStatus(BorrowedBookStatus status) {
        this.status = status;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public int getFinePaise() {
        return finePaise;
    }

    public void setFinePaise(int finePaise) {
        this.finePaise = finePaise;
    }

    @Override
    public String toString() {
        return "BorrowedBookEntity{" +
                "bookCopy=" + bookCopy +
                ", user=" + user +
                ", returnDate=" + returnDate +
                ", status=" + status +
                ", remarks='" + remarks + '\'' +
                ", finePaise=" + finePaise +
                '}';
    }
}
