package entity;

public class LibraryRackEntity extends BaseEntity implements Comparable<LibraryRackEntity>, Cloneable {
    private final int num;
    private int capacity;
    private LibraryEntity library;

    public LibraryRackEntity(int num, int capacity, LibraryEntity library) {
        this.num = num;
        this.capacity = capacity;
        this.library = library;
    }

    public int getNum() {
        return num;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    public LibraryEntity getLibrary() {
        return library;
    }

    public LibraryRackEntity setLibrary(LibraryEntity library) {
        LibraryRackEntity newLibraryRack = this.clone();
        newLibraryRack.library = library;
        return newLibraryRack;
    }

    @Override
    public int compareTo(LibraryRackEntity o) {
        return this.num - o.num;
    }

    @Override
    public String toString() {
        return "LibraryRackEntity{" +
                "num=" + num +
                ", capacity=" + capacity +
                ", library=" + library +
                '}';
    }

    @Override
    public LibraryRackEntity clone() {
        try {
            LibraryRackEntity clone = (LibraryRackEntity) super.clone();
            // TODO: copy mutable state here, so the clone can't change the internals of the original
            return clone;
        } catch (CloneNotSupportedException e) {
            throw new AssertionError();
        }
    }
}
