package com.sipetu.repository;

import com.sipetu.model.Tugas;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class InMemoryRepositoryTest {

    private InMemoryRepository<Tugas, Long> repo;

    @BeforeEach
    void siapkan() {
        repo = new InMemoryRepository<>(Tugas::getId);
    }

    private Tugas buatTugas(Long id, String judul) {
        Tugas t = new Tugas();
        t.setId(id);
        t.setTitle(judul);
        t.setDeadline(LocalDate.now().plusDays(2));
        return t;
    }

    @Test
    @DisplayName("Simpan dan cari tugas mengembalikan Optional yang sesuai")
    void simpanDanCariBerdasarkanIdMengembalikanOptional() {
        Tugas t = buatTugas(1L, "Tugas PBO");
        repo.save(t);

        assertAll(
                () -> assertTrue(repo.findById(1L).isPresent()),
                () -> assertEquals("Tugas PBO", repo.findById(1L).get().getTitle()),
                () -> assertTrue(repo.findById(99L).isEmpty())
        );
    }

    @Test
    @DisplayName("findAll menjaga urutan pemasukan data")
    void findAllMenjagaUrutanMasuk() {
        repo.save(buatTugas(1L, "Pertama"));
        repo.save(buatTugas(2L, "Kedua"));

        List<Tugas> semua = repo.findAll();
        assertAll(
                () -> assertEquals(2, semua.size()),
                () -> assertEquals("Pertama", semua.get(0).getTitle()),
                () -> assertEquals("Kedua", semua.get(1).getTitle())
        );
    }

    @Test
    @DisplayName("deleteById menghapus entitas dan mengembalikan false jika tidak ada")
    void deleteByIdMengembalikanTrueLaluFalseJikaSudahDihapus() {
        repo.save(buatTugas(5L, "Hapus Saya"));
        assertAll(
                () -> assertTrue(repo.deleteById(5L)),
                () -> assertFalse(repo.deleteById(5L)),
                () -> assertEquals(0, repo.count())
        );
    }
}
