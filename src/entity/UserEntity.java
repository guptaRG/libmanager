package entity;

public class UserEntity extends BaseEntity {
    private String name;
    private int duesPaise;

    public UserEntity(String name) {
        super();
        this.name = name;
        this.duesPaise = 0;
    }

    public int getDuesPaise() {
        return duesPaise;
    }

    public void setDuesPaise(int duesPaise) {
        this.duesPaise = duesPaise;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
