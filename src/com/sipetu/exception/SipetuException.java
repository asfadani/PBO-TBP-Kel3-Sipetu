package com.sipetu.exception;

/**
 * Induk exception bisnis untuk aplikasi SIPETU (checked exception).
 * Dipakai untuk kesalahan domain yang dapat dipulihkan dan ditangani pemanggil.
 */
public class SipetuException extends Exception {
    private static final long serialVersionUID = 1L;

    public SipetuException(String pesan) {
        super(pesan);
    }

    public SipetuException(String pesan, Throwable sebab) {
        super(pesan, sebab);
    }
}
