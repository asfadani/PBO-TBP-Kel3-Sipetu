package com.sipetu.exception;

/**
 * Dilempar ketika tugas dengan ID tertentu tidak ditemukan di penyimpanan.
 */
public class TugasTidakDitemukanException extends SipetuException {
    private static final long serialVersionUID = 1L;
    private final Long taskId;

    public TugasTidakDitemukanException(Long taskId) {
        super("Tugas dengan ID " + taskId + " tidak ditemukan");
        this.taskId = taskId;
    }

    public Long getTaskId() {
        return taskId;
    }
}
