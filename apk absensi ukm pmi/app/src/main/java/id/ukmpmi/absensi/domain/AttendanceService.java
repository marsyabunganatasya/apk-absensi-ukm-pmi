package id.ukmpmi.absensi.domain;

import java.util.List;
import java.util.Map;

public final class AttendanceService {
    private final AttendanceRepository repository;

    public AttendanceService(AttendanceRepository repository) {
        this.repository = repository;
    }

    public List<Member> getMembers() {
        return repository.getMembers();
    }

    public Map<Long, AttendanceStatus> getAttendanceForDate(String date) {
        return repository.getAttendanceForDate(date);
    }

    public void addMember(String fullName, String studentNumber, String division) {
        String cleanName = clean(fullName);
        String cleanNumber = clean(studentNumber);
        String cleanDivision = clean(division);

        if (cleanName.isEmpty() || cleanNumber.isEmpty() || cleanDivision.isEmpty()) {
            throw new IllegalArgumentException("Nama, NIM/NPM, dan divisi wajib diisi.");
        }
        if (cleanNumber.length() < 3) {
            throw new IllegalArgumentException("NIM/NPM minimal terdiri dari 3 karakter.");
        }

        for (Member member : repository.getMembers()) {
            if (member.getStudentNumber().equalsIgnoreCase(cleanNumber)) {
                throw new IllegalArgumentException("NIM/NPM tersebut sudah terdaftar.");
            }
        }
        repository.addMember(cleanName, cleanNumber, cleanDivision);
    }

    public void setAttendance(long memberId, String date, AttendanceStatus status) {
        if (memberId <= 0 || date == null || date.trim().isEmpty() || status == null) {
            throw new IllegalArgumentException("Data absensi tidak valid.");
        }
        repository.setAttendance(memberId, date, status);
    }

    private String clean(String value) {
        return value == null ? "" : value.trim().replaceAll("\\s+", " ");
    }
}
