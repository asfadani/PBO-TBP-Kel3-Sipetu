package com.sipetu.service;

import com.sipetu.exception.StatusTidakValidException;
import com.sipetu.exception.TugasTidakDitemukanException;
import com.sipetu.model.Kelas;
import com.sipetu.model.Priority;
import com.sipetu.model.Tugas;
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
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class TugasDanPengingatIntegrationTest {

    private DataStore store;
    private AuthService authService;
    private AdminService adminService;
    private KelasService kelasService;
    private TugasService tugasService;
    private PengingatService pengingatService;
    private User sekretaris;
    private User pelajar;
    private Kelas kelasUtama;

    @BeforeEach
    void siapkan() throws Exception {
        hapusDataFile();
        store = DataStore.loadOrCreate();
        authService = new AuthService(store);
        adminService = new AdminService(store);
        kelasService = new KelasService(store);
        tugasService = new TugasService(store);
        pengingatService = new PengingatService(tugasService, kelasService);

        sekretaris = authService.getUserByToken(authService.login("sekretaris", "sekretaris123"));
        pelajar = authService.getUserByToken(authService.login("pelajar", "pelajar123"));
        kelasService.enroll(sekretaris.getId(), "SIPT-ABC123");
        kelasService.enroll(pelajar.getId(), "SIPT-ABC123");
        kelasUtama = adminService.listKelas().get(0);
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
    @DisplayName("Integrasi 1: Alur tugas bersama, isolasi kelas, update status, dan pengingat")
    void alurLengkapTugasBersamaIsolasiKelasDanProgres() throws Exception {
        Kelas kelasLain = adminService.createKelas("Kelas Lain", "Tidak diikuti pelajar", 1L);
        Tugas t1 = tugasService.create("Tugas PBO", "Buat UML", "PBO", LocalDate.now().plusDays(2),
                Priority.HIGH, Tugas.JenisTugas.BERSAMA, sekretaris.getId(), null, kelasUtama.getId(), null, "GCR", "PDF");
        tugasService.create("Tugas Rahasia", "Khusus kelas lain", "PBO", LocalDate.now().plusDays(1),
                Priority.LOW, Tugas.JenisTugas.BERSAMA, sekretaris.getId(), null, kelasLain.getId(), null, "GCR", "PDF");

        List<Tugas> visible = tugasService.findSharedByKelasIds(kelasService.findKelasIdsByUserId(pelajar.getId()));
        tugasService.setStatus(t1.getId(), pelajar.getId(), "SELESAI", "Sudah dikumpulkan");

        assertAll(
                () -> assertEquals(1, visible.size()),
                () -> assertEquals(t1.getId(), visible.get(0).getId()),
                () -> assertEquals(1, tugasService.countStatus(t1.getId(), "SELESAI")),
                () -> assertEquals(1, pengingatService.getUpcoming(sekretaris).size()),
                () -> assertTrue(pengingatService.getUpcoming(pelajar).isEmpty())
        );
    }

    @Test
    @DisplayName("TC-10: setStatus pada tugas yang tidak ada melempar TugasTidakDitemukanException")
    void setStatusTugasTidakAdaMelemparTugasTidakDitemukanException() {
        TugasTidakDitemukanException ex = assertThrows(TugasTidakDitemukanException.class,
                () -> tugasService.setStatus(9999L, pelajar.getId(), "SELESAI", ""));
        assertEquals(9999L, ex.getTaskId());
    }

    @ParameterizedTest(name = "TC-11: status tidak valid [{0}] melempar StatusTidakValidException")
    @NullAndEmptySource
    @ValueSource(strings = {"NGAWUR", "PENDING"})
    void setStatusTidakValidMelemparStatusTidakValidException(String status) {
        Tugas t = tugasService.create("Tugas Uji", "Desc", "PBO", LocalDate.now().plusDays(1),
                Priority.MEDIUM, Tugas.JenisTugas.PRIBADI, pelajar.getId(), pelajar.getId(), null, null, "", "");

        assertThrows(StatusTidakValidException.class,
                () -> tugasService.setStatus(t.getId(), pelajar.getId(), status, ""));
    }

    @Test
    @DisplayName("TC-12: Batas hari pengingat upcoming (0..3) dan overdue (<0)")
    void pengingatUpcomingBatasHariNolTigaEmpatDanOverdue() {
        tugasService.create("Overdue", "", "PBO", LocalDate.now().minusDays(1),
                Priority.HIGH, Tugas.JenisTugas.PRIBADI, pelajar.getId(), pelajar.getId(), null, null, "", "");
        tugasService.create("Hari Ini", "", "PBO", LocalDate.now(),
                Priority.HIGH, Tugas.JenisTugas.PRIBADI, pelajar.getId(), pelajar.getId(), null, null, "", "");
        tugasService.create("Batas Atas", "", "PBO", LocalDate.now().plusDays(3),
                Priority.MEDIUM, Tugas.JenisTugas.PRIBADI, pelajar.getId(), pelajar.getId(), null, null, "", "");
        tugasService.create("Luar Batas", "", "PBO", LocalDate.now().plusDays(4),
                Priority.LOW, Tugas.JenisTugas.PRIBADI, pelajar.getId(), pelajar.getId(), null, null, "", "");

        assertAll(
                () -> assertEquals(2, pengingatService.getUpcoming(pelajar).size(), "H+0 dan H+3 masuk upcoming"),
                () -> assertEquals(1, pengingatService.getOverdue(pelajar).size(), "H-1 masuk overdue")
        );
    }

    @Test
    @DisplayName("Integrasi 2 & Regresi: ringkasan TreeMap terurut abjad dan findPersonalByUser(null) aman")
    void ringkasanBelumSelesaiPerSubjectTerurutTreeMapDanFindPersonalNullAman() {
        tugasService.create("T1", "", "Statistika", LocalDate.now().plusDays(2),
                Priority.MEDIUM, Tugas.JenisTugas.PRIBADI, pelajar.getId(), pelajar.getId(), null, null, "", "");
        tugasService.create("T2", "", "Algoritma", LocalDate.now().plusDays(2),
                Priority.MEDIUM, Tugas.JenisTugas.PRIBADI, pelajar.getId(), pelajar.getId(), null, null, "", "");

        Map<String, Long> ringkasan = pengingatService.ringkasanBelumSelesaiPerSubject(pelajar);
        List<String> keys = new ArrayList<>(ringkasan.keySet());

        assertAll(
                () -> assertEquals(List.of("Algoritma", "Statistika"), keys),
                () -> assertTrue(tugasService.findPersonalByUser(null).isEmpty())
        );
    }
}
