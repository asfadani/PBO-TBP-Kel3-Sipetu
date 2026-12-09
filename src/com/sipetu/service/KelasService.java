package com.sipetu.service;

import com.sipetu.exception.EnrollGagalException;
import com.sipetu.model.*;
import com.sipetu.repository.DataStore;

import java.util.*;

public class KelasService {
    private final DataStore store;

    public KelasService(DataStore store) {
        this.store = store;
    }

    public synchronized EnrollmentKelas enroll(Long userId, String kodeEnroll) throws EnrollGagalException {
        if (userId == null || !store.getUsers().containsKey(userId)) {
            throw new EnrollGagalException(kodeEnroll, EnrollGagalException.Alasan.USER_TIDAK_DITEMUKAN,
                    "Pengguna tidak ditemukan");
        }
        if (kodeEnroll == null || kodeEnroll.isBlank()) {
            throw new EnrollGagalException(kodeEnroll, EnrollGagalException.Alasan.KODE_KOSONG,
                    "Kode enroll tidak boleh kosong");
        }
        String cleanKode = kodeEnroll.trim();
        Kelas target = cariKelasByKode(cleanKode)
                .orElseThrow(() -> new EnrollGagalException(cleanKode,
                        EnrollGagalException.Alasan.KODE_TIDAK_DITEMUKAN,
                        "Kode enroll '" + cleanKode + "' tidak ditemukan"));

        if (sudahTerdaftar(target.getId(), userId)) {
            throw new EnrollGagalException(cleanKode, EnrollGagalException.Alasan.SUDAH_TERDAFTAR,
                    "Pengguna sudah terdaftar di kelas " + target.getNama());
        }

        EnrollmentKelas enrollment = new EnrollmentKelas(store.nextEnrollId(), target.getId(), userId);
        store.getEnrollments().put(enrollment.getId(), enrollment);
        store.persist();
        return enrollment;
    }

    private Optional<Kelas> cariKelasByKode(String cleanKode) {
        return store.getClasses().values().stream()
                .filter(k -> k.getKodeEnroll().equalsIgnoreCase(cleanKode))
                .findFirst();
    }

    private boolean sudahTerdaftar(Long classId, Long userId) {
        return store.getEnrollments().values().stream()
                .anyMatch(e -> e.getClassId().equals(classId) && e.getUserId().equals(userId));
    }

    public synchronized List<Kelas> findByUserId(Long userId) {
        List<Kelas> result = new ArrayList<>();
        for (EnrollmentKelas e : store.getEnrollments().values()) {
            if (e.getUserId().equals(userId)) {
                Kelas k = store.getClasses().get(e.getClassId());
                if (k != null) result.add(k);
            }
        }
        return result;
    }

    public synchronized List<Long> findKelasIdsByUserId(Long userId) {
        List<Long> ids = new ArrayList<>();
        for (EnrollmentKelas e : store.getEnrollments().values()) {
            if (e.getUserId().equals(userId)) {
                ids.add(e.getClassId());
            }
        }
        return ids;
    }

    public synchronized long countPelajarByClassId(Long classId) {
        if (classId == null) return 0;
        long count = 0;
        for (EnrollmentKelas e : store.getEnrollments().values()) {
            if (e.getClassId().equals(classId)) {
                User u = store.getUsers().get(e.getUserId());
                if (u != null && (u.getRole() == Role.PELAJAR || u.getRole() == Role.SEKRETARIS)) {
                    count++;
                }
            }
        }
        return count;
    }
}
