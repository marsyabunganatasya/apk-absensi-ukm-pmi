package id.ukmpmi.absensi;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.webkit.JavascriptInterface;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import id.ukmpmi.absensi.data.SQLiteAttendanceRepository;
import id.ukmpmi.absensi.domain.AttendanceService;
import id.ukmpmi.absensi.domain.AttendanceStatus;
import id.ukmpmi.absensi.domain.Member;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class MainActivity extends Activity {
    private SQLiteAttendanceRepository repository;
    private AttendanceService attendanceService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        repository = new SQLiteAttendanceRepository(this);
        attendanceService = new AttendanceService(repository);

        WebView webView = new WebView(this);
        webView.setBackgroundColor(0xFFF4F7F6);
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(false);
        settings.setAllowFileAccess(true);
        settings.setAllowContentAccess(false);
        settings.setAllowFileAccessFromFileURLs(false);
        settings.setAllowUniversalAccessFromFileURLs(false);
        settings.setSupportZoom(false);

        webView.addJavascriptInterface(new AppBridge(), "PMI");
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                Uri uri = request.getUrl();
                String path = uri.getPath();
                return !"file".equals(uri.getScheme())
                        || path == null
                        || !path.startsWith("/android_asset/");
            }
        });
        setContentView(webView);
        webView.loadUrl("file:///android_asset/index.html");
    }

    @Override
    protected void onDestroy() {
        if (repository != null) {
            repository.close();
        }
        super.onDestroy();
    }

    private String today() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
    }

    private String todayLabel() {
        return new SimpleDateFormat("EEEE, d MMMM yyyy",
                new Locale("id", "ID")).format(new Date());
    }

    private String errorResponse(String message) {
        JSONObject response = new JSONObject();
        try {
            response.put("ok", false);
            response.put("error", message == null ? "Terjadi kesalahan." : message);
            return response.toString();
        } catch (JSONException exception) {
            throw new IllegalStateException("Gagal membentuk respons aplikasi.", exception);
        }
    }

    private String successResponse() {
        JSONObject response = new JSONObject();
        try {
            response.put("ok", true);
            return response.toString();
        } catch (JSONException exception) {
            throw new IllegalStateException("Gagal membentuk respons aplikasi.", exception);
        }
    }

    public final class AppBridge {
        @JavascriptInterface
        public String getData() {
            try {
                List<Member> members = attendanceService.getMembers();
                Map<Long, AttendanceStatus> attendance =
                        attendanceService.getAttendanceForDate(today());
                JSONArray memberArray = new JSONArray();
                for (Member member : members) {
                    AttendanceStatus status = attendance.get(member.getId());
                    JSONObject row = new JSONObject();
                    row.put("id", member.getId());
                    row.put("name", member.getFullName());
                    row.put("number", member.getStudentNumber());
                    row.put("division", member.getDivision());
                    row.put("status", status == null
                            ? AttendanceStatus.PENDING.name() : status.name());
                    memberArray.put(row);
                }

                JSONObject response = new JSONObject();
                response.put("ok", true);
                response.put("today", today());
                response.put("dateLabel", todayLabel());
                response.put("members", memberArray);
                return response.toString();
            } catch (JSONException exception) {
                return errorResponse("Gagal menyiapkan data absensi.");
            } catch (RuntimeException exception) {
                return errorResponse("Gagal membaca data: " + exception.getMessage());
            }
        }

        @JavascriptInterface
        public String addMember(String name, String number, String division) {
            try {
                attendanceService.addMember(name, number, division);
                return successResponse();
            } catch (IllegalArgumentException exception) {
                return errorResponse(exception.getMessage());
            } catch (RuntimeException exception) {
                return errorResponse("Gagal menyimpan anggota: " + exception.getMessage());
            }
        }

        @JavascriptInterface
        public String setAttendance(String memberId, String statusName) {
            try {
                long id = Long.parseLong(memberId);
                AttendanceStatus status = AttendanceStatus.valueOf(statusName);
                attendanceService.setAttendance(id, today(), status);
                return successResponse();
            } catch (IllegalArgumentException exception) {
                return errorResponse("Data status absensi tidak valid.");
            } catch (RuntimeException exception) {
                return errorResponse("Gagal mencatat absensi: " + exception.getMessage());
            }
        }

        @JavascriptInterface
        public void shareReport(String report) {
            runOnUiThread(() -> {
                try {
                    Intent intent = new Intent(Intent.ACTION_SEND);
                    intent.setType("text/plain");
                    intent.putExtra(Intent.EXTRA_SUBJECT,
                            "Rekap Absensi UKM PMI - " + todayLabel());
                    intent.putExtra(Intent.EXTRA_TEXT, report);
                    startActivity(Intent.createChooser(intent, "Bagikan rekap absensi"));
                } catch (android.content.ActivityNotFoundException exception) {
                    Toast.makeText(MainActivity.this,
                            "Tidak ada aplikasi untuk membagikan rekap.",
                            Toast.LENGTH_LONG).show();
                }
            });
        }
    }
}
