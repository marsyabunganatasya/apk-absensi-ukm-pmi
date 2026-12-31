package id.ukmpmi.absensi.domain;

public enum AttendanceStatus {
    PENDING("Belum diisi") {
        @Override
        public String getDescription() {
            return "Status kehadiran belum dicatat.";
        }
    },
    PRESENT("Hadir") {
        @Override
        public String getDescription() {
            return "Anggota hadir pada kegiatan hari ini.";
        }
    },
    PERMISSION("Izin") {
        @Override
        public String getDescription() {
            return "Anggota menyampaikan izin.";
        }
    },
    SICK("Sakit") {
        @Override
        public String getDescription() {
            return "Anggota tidak hadir karena sakit.";
        }
    },
    ABSENT("Alpa") {
        @Override
        public String getDescription() {
            return "Anggota tidak hadir tanpa keterangan.";
        }
    };

    private final String label;

    AttendanceStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public abstract String getDescription();

    public static AttendanceStatus fromStorage(String value) {
        if (value == null) {
            throw new IllegalStateException("Status absensi tersimpan kosong.");
        }
        try {
            return valueOf(value);
        } catch (IllegalArgumentException exception) {
            throw new IllegalStateException("Status absensi tersimpan tidak dikenal: " + value,
                    exception);
        }
    }
}
