package id.ukmpmi.absensi.domain;

import java.util.List;
import java.util.Map;

public interface AttendanceRepository {
    List<Member> getMembers();

    void addMember(String fullName, String studentNumber, String division);

    Map<Long, AttendanceStatus> getAttendanceForDate(String date);

    void setAttendance(long memberId, String date, AttendanceStatus status);
}
