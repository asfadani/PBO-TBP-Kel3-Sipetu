package com.sipetu.service;

import com.sipetu.exception.EnrollGagalException;
import com.sipetu.model.EnrollmentKelas;
import com.sipetu.model.User;
import com.sipetu.repository.DataStore;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.File;

import static org.junit.jupiter.api.Assertions.*;

class KelasServiceTest {

    private DataStore store;
    private AuthService authService;
    private KelasService kelasService;
    private User pelajar;

    @BeforeEach
    void siapkan() {
        hapusDataFile();
        store = DataStore.loadOrCreate();
        authService = new AuthService(store);
        kelasService = new KelasService(store);
        pelajar = authService.getUserByToken(authService.login("pelajar", "pelajar123"));
    }

    @AfterEach
    void bersihkan() {
        hapusDataFile();
    }

    private void hapusDataFile() {
        File f = new File("data/sipetu.dat");
        if (f.exists()) {
            f.delete();
        }
    }

    @Test
    @DisplayName("TC-06: Enroll kode valid case-insensitive berhasil menyimpan keanggotaan")
    void enrollValidCaseInsensitiveBerhasil() throws Exception {
        EnrollmentKelas enrollment = kelasService.enroll(pelajar.getId(), "  sipt-abc123  ");
        assertAll(
                () -> assertNotNull(enrollment.getId()),
                () -> assertEquals(1, kelasService.findByUserId(pelajar.getId()).size())
        );
    }

    @ParameterizedTest(name = "TC-07: kode enroll kosong [{0}] ditolak")
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void enrollKodeKosongMelemparEnrollGagalException(String kode) {
        EnrollGagalException ex = assertThrows(EnrollGagalException.class,
                () -> kelasService.enroll(pelajar.getId(), kode));
        assertEquals(EnrollGagalException.Alasan.KODE_KOSONG, ex.getAlasan());
    }

    @Test
    @DisplayName("TC-08/09: Kode tidak ditemukan dan enroll duplikat melempar EnrollGagalException")
    void enrollKodeTidakDitemukanDanDuplikatMelemparException() throws Exception {
        EnrollGagalException notFound = assertThrows(EnrollGagalException.class,
                () -> kelasService.enroll(pelajar.getId(), "SALAH-999"));
        kelasService.enroll(pelajar.getId(), "SIPT-ABC123");
        EnrollGagalException already = assertThrows(EnrollGagalException.class,
                () -> kelasService.enroll(pelajar.getId(), "SIPT-ABC123"));

        assertAll(
                () -> assertEquals(EnrollGagalException.Alasan.KODE_TIDAK_DITEMUKAN, notFound.getAlasan()),
                () -> assertEquals(EnrollGagalException.Alasan.SUDAH_TERDAFTAR, already.getAlasan())
        );
    }

    @Test
    @DisplayName("Regresi Bug 2: Enroll user tidak terdaftar ditolak dengan USER_TIDAK_DITEMUKAN")
    void enrollUserTidakAdaMelemparEnrollGagalException() {
        EnrollGagalException ex = assertThrows(EnrollGagalException.class,
                () -> kelasService.enroll(99999L, "SIPT-ABC123"));
        assertEquals(EnrollGagalException.Alasan.USER_TIDAK_DITEMUKAN, ex.getAlasan());
    }
}
