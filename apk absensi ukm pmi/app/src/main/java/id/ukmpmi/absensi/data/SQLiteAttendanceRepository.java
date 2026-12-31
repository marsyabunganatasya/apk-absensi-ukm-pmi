package id.ukmpmi.absensi.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import id.ukmpmi.absensi.domain.AttendanceRepository;
import id.ukmpmi.absensi.domain.AttendanceStatus;
import id.ukmpmi.absensi.domain.Member;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class SQLiteAttendanceRepository extends SQLiteOpenHelper
        implements AttendanceRepository {
    private static final String DATABASE_NAME = "pmi_hadir.db";
    private static final int DATABASE_VERSION = 1;
    private static final String TABLE_MEMBERS = "members";
    private static final String TABLE_ATTENDANCE = "attendance";

    public SQLiteAttendanceRepository(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_MEMBERS + " ("
                + "_id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "full_name TEXT NOT NULL, "
                + "student_number TEXT NOT NULL COLLATE NOCASE UNIQUE, "
                + "division TEXT NOT NULL)");
        db.execSQL("CREATE TABLE " + TABLE_ATTENDANCE + " ("
                + "member_id INTEGER NOT NULL, "
                + "attendance_date TEXT NOT NULL, "
                + "status TEXT NOT NULL, "
                + "PRIMARY KEY(member_id, attendance_date), "
                + "FOREIGN KEY(member_id) REFERENCES " + TABLE_MEMBERS
                + "(_id) ON DELETE CASCADE)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion != newVersion) {
            throw new IllegalStateException(
                    "Migrasi database belum tersedia untuk versi " + oldVersion + " ke " + newVersion);
        }
    }

    @Override
    public List<Member> getMembers() {
        List<Member> members = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor cursor = db.query(TABLE_MEMBERS,
                new String[]{"_id", "full_name", "student_number", "division"},
                null, null, null, null, "full_name COLLATE NOCASE ASC")) {
            while (cursor.moveToNext()) {
                members.add(new Member(
                        cursor.getLong(0),
                        cursor.getString(1),
                        cursor.getString(2),
                        cursor.getString(3)));
            }
        }
        return members;
    }

    @Override
    public void addMember(String fullName, String studentNumber, String division) {
        ContentValues values = new ContentValues();
        values.put("full_name", fullName);
        values.put("student_number", studentNumber);
        values.put("division", division);
        getWritableDatabase().insertOrThrow(TABLE_MEMBERS, null, values);
    }

    @Override
    public Map<Long, AttendanceStatus> getAttendanceForDate(String date) {
        Map<Long, AttendanceStatus> attendance = new LinkedHashMap<>();
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor cursor = db.query(TABLE_ATTENDANCE,
                new String[]{"member_id", "status"},
                "attendance_date = ?", new String[]{date},
                null, null, null)) {
            while (cursor.moveToNext()) {
                attendance.put(cursor.getLong(0),
                        AttendanceStatus.fromStorage(cursor.getString(1)));
            }
        }
        return attendance;
    }

    @Override
    public void setAttendance(long memberId, String date, AttendanceStatus status) {
        SQLiteDatabase db = getWritableDatabase();
        if (status == AttendanceStatus.PENDING) {
            db.delete(TABLE_ATTENDANCE,
                    "member_id = ? AND attendance_date = ?",
                    new String[]{String.valueOf(memberId), date});
            return;
        }

        ContentValues values = new ContentValues();
        values.put("member_id", memberId);
        values.put("attendance_date", date);
        values.put("status", status.name());
        db.insertWithOnConflict(TABLE_ATTENDANCE, null, values,
                SQLiteDatabase.CONFLICT_REPLACE);
    }
}
