package com.sipetu.exception;

/**
 * Dilempar ketika proses enroll pengguna ke kelas gagal karena alasan bisnis.
 */
public class EnrollGagalException extends SipetuException {
    private static final long serialVersionUID = 1L;

    public enum Alasan {
        KODE_KOSONG,
        KODE_TIDAK_DITEMUKAN,
        SUDAH_TERDAFTAR,
        USER_TIDAK_DITEMUKAN
    }

    private final String kodeEnroll;
    private final Alasan alasan;

    public EnrollGagalException(String kodeEnroll, Alasan alasan, String pesan) {
        super(pesan);
        this.kodeEnroll = kodeEnroll;
        this.alasan = alasan;
    }

    public String getKodeEnroll() {
        return kodeEnroll;
    }

    public Alasan getAlasan() {
        return alasan;
    }
}
