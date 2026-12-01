package com.sipetu.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class TugasTest {

    @ParameterizedTest(name = "TC-01: judul tidak valid [{0}] ditolak")
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\t"})
    void judulKosongAtauNullDitolak(String judul) {
        Tugas t = new Tugas();
        assertThrows(IllegalArgumentException.class, () -> t.setTitle(judul));
    }

    @Test
    @DisplayName("TC-02: deadline null ditolak saat setDeadline")
    void deadlineNullDitolakSaatSet() {
        Tugas t = new Tugas();
        assertThrows(IllegalArgumentException.class, () -> t.setDeadline(null));
    }

    @Test
    @DisplayName("Regresi Bug 1: daysUntilDeadline saat deadline null melempar IllegalStateException, bukan NPE")
    void daysUntilDeadlineSaatDeadlineNullMelemparIllegalState() {
        Tugas t = new Tugas();
        assertAll(
                () -> assertThrows(IllegalStateException.class, t::daysUntilDeadline),
                () -> assertFalse(t.isOverdue(), "isOverdue saat deadline null harus false")
        );
    }

    @ParameterizedTest(name = "TC-03/04: offset hari {0} -> overdue={1}")
    @CsvSource({
            "-1, true",
            "0, false",
            "1, false",
            "3, false"
    })
    void isOverdueBatasNilaiTanggal(long offsetHari, boolean expectedOverdue) {
        Tugas t = new Tugas();
        t.setTitle("Tugas Uji");
        t.setDeadline(LocalDate.now().plusDays(offsetHari));
        assertEquals(expectedOverdue, t.isOverdue());
    }

    @Test
    @DisplayName("TC-05: dua objek Tugas dengan ID sama dianggap satu di HashSet")
    void equalsDanHashCodeDiHashSet() {
        Tugas t1 = new Tugas();
        t1.setId(10L);
        t1.setTitle("Tugas A");

        Tugas t2 = new Tugas();
        t2.setId(10L);
        t2.setTitle("Tugas A Duplikat");

        Set<Tugas> set = new HashSet<>();
        set.add(t1);
        set.add(t2);

        assertEquals(1, set.size(), "Tugas dengan ID sama harus digabung di HashSet");
    }
}
