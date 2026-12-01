package com.sipetu.exception;

/**
 * Dilempar ketika status pengerjaan tugas tidak sesuai nilai yang diizinkan (SELESAI / BELUM).
 */
public class StatusTidakValidException extends SipetuException {
    private static final long serialVersionUID = 1L;
    private final String status;

    public StatusTidakValidException(String status) {
        super("Status tugas tidak valid: '" + status + "'. Gunakan SELESAI atau BELUM");
        this.status = status;
    }

    public String getStatus() {
        return status;
    }
}
