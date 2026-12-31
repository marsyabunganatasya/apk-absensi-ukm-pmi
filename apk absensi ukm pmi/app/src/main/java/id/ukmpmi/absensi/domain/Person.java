package id.ukmpmi.absensi.domain;

public abstract class Person {
    private final long id;
    private final String fullName;

    protected Person(long id, String fullName) {
        this.id = id;
        this.fullName = fullName;
    }

    public long getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public abstract String getIdentityLabel();
}
