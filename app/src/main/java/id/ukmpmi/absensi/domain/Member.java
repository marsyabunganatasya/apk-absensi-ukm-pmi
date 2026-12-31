package id.ukmpmi.absensi.domain;

public final class Member extends Person {
    private final String studentNumber;
    private final String division;

    public Member(long id, String fullName, String studentNumber, String division) {
        super(id, fullName);
        this.studentNumber = studentNumber;
        this.division = division;
    }

    public String getStudentNumber() {
        return studentNumber;
    }

    public String getDivision() {
        return division;
    }

    @Override
    public String getIdentityLabel() {
        return studentNumber + "  ·  " + division;
    }
}
