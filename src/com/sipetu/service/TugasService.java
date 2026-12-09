package com.sipetu.service;

import com.sipetu.exception.StatusTidakValidException;
import com.sipetu.exception.TugasTidakDitemukanException;
import com.sipetu.model.*;
import com.sipetu.repository.DataStore;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

public class TugasService {
    private final DataStore store;

    public TugasService(DataStore store) {
        this.store = store;
    }

    public synchronized Tugas create(String title, String deskripsi, String subject, LocalDate deadline,
                                     Priority priority, Tugas.JenisTugas jenis, Long pembuatId, Long pemilikId,
                                     Long kelasId, Long bidangStudiId, String tempatPengumpulan, String formatDokumen) {
        Tugas t = new Tugas();
        t.setId(store.nextTugasId());
        t.setTitle(title);
        t.setDeskripsi(deskripsi == null ? "" : deskripsi);
        t.setSubject(subject);
        t.setDeadline(deadline);
        t.setPriority(priority != null ? priority : Priority.MEDIUM);
        t.setDone(false);
        t.setJenis(jenis);
        t.setPembuatId(pembuatId);
        t.setPemilikId(pemilikId);
        t.setKelasId(kelasId);
        t.setBidangStudiId(bidangStudiId);
        t.setTempatPengumpulan(tempatPengumpulan == null ? "" : tempatPengumpulan);
        t.setFormatDokumen(formatDokumen == null ? "" : formatDokumen);
        store.getTasks().put(t.getId(), t);
        store.persist();
        return t;
    }

    public synchronized Tugas ambilById(Long id) throws TugasTidakDitemukanException {
        if (id == null) {
            throw new TugasTidakDitemukanException(null);
        }
        return Optional.ofNullable(store.getTasks().get(id))
                .orElseThrow(() -> new TugasTidakDitemukanException(id));
    }

    public synchronized Tugas update(Long id, String title, String deskripsi, String subject, LocalDate deadline,
                                     Priority priority, String tempatPengumpulan, String formatDokumen)
            throws TugasTidakDitemukanException {
        Tugas t = ambilById(id);
        if (title != null && !title.isBlank()) t.setTitle(title);
        if (deskripsi != null) t.setDeskripsi(deskripsi);
        if (subject != null && !subject.isBlank()) t.setSubject(subject);
        if (deadline != null) t.setDeadline(deadline);
        if (priority != null) t.setPriority(priority);
        if (tempatPengumpulan != null) t.setTempatPengumpulan(tempatPengumpulan);
        if (formatDokumen != null) t.setFormatDokumen(formatDokumen);
        store.persist();
        return t;
    }

    public synchronized void delete(Long id) throws TugasTidakDitemukanException {
        if (id == null || store.getTasks().remove(id) == null) {
            throw new TugasTidakDitemukanException(id);
        }
        store.getDetails().values().removeIf(d -> d.getTaskId().equals(id));
        store.persist();
    }

    public synchronized Tugas findById(Long id) {
        return id == null ? null : store.getTasks().get(id);
    }

    public synchronized List<Tugas> findSharedByKelasIds(List<Long> kelasIds) {
        if (kelasIds == null || kelasIds.isEmpty()) return List.of();
        Set<Long> idSet = new HashSet<>(kelasIds);
        List<Tugas> result = new ArrayList<>();
        for (Tugas t : store.getTasks().values()) {
            if (t.getJenis() == Tugas.JenisTugas.BERSAMA && t.getKelasId() != null && idSet.contains(t.getKelasId())) {
                result.add(t);
            }
        }
        return result;
    }

    public synchronized List<Tugas> findPersonalByUser(Long userId) {
        if (userId == null) return List.of();
        List<Tugas> result = new ArrayList<>();
        for (Tugas t : store.getTasks().values()) {
            if (t.getJenis() == Tugas.JenisTugas.PRIBADI && userId.equals(t.getPemilikId())) {
                result.add(t);
            }
        }
        return result;
    }

    public synchronized void setStatus(Long taskId, Long userId, String status, String keterangan)
            throws TugasTidakDitemukanException, StatusTidakValidException {
        Tugas t = ambilById(taskId);
        String normStatus = normalisasiStatus(status);
        if (t.getJenis() == Tugas.JenisTugas.PRIBADI) {
            t.setDone("SELESAI".equals(normStatus));
        }
        DetailTugas existing = findDetail(taskId, userId);
        if (existing == null) {
            DetailTugas d = new DetailTugas(store.nextDetailId(), taskId, userId, normStatus,
                    keterangan == null ? "" : keterangan, LocalDateTime.now());
            store.getDetails().put(d.getId(), d);
        } else {
            existing.setStatus(normStatus);
            if (keterangan != null) existing.setKeterangan(keterangan);
            existing.setUpdatedAt(LocalDateTime.now());
        }
        store.persist();
    }

    private String normalisasiStatus(String status) throws StatusTidakValidException {
        if (status == null || status.isBlank()) {
            throw new StatusTidakValidException(status);
        }
        String upper = status.trim().toUpperCase(Locale.ROOT);
        if (!"SELESAI".equals(upper) && !"BELUM".equals(upper)) {
            throw new StatusTidakValidException(status);
        }
        return upper;
    }

    private DetailTugas findDetail(Long taskId, Long studentId) {
        for (DetailTugas d : store.getDetails().values()) {
            if (d.getTaskId().equals(taskId) && d.getStudentId().equals(studentId)) {
                return d;
            }
        }
        return null;
    }

    public synchronized String getStudentStatus(Long taskId, Long studentId) {
        DetailTugas d = findDetail(taskId, studentId);
        if (d != null) return d.getStatus();
        Tugas t = store.getTasks().get(taskId);
        if (t != null && t.getJenis() == Tugas.JenisTugas.PRIBADI) {
            return t.isDone() ? "SELESAI" : "BELUM";
        }
        return "BELUM";
    }

    public synchronized long countStatus(Long taskId, String status) {
        long count = 0;
        for (DetailTugas d : store.getDetails().values()) {
            if (d.getTaskId().equals(taskId) && status.equalsIgnoreCase(d.getStatus())) {
                User u = store.getUsers().get(d.getStudentId());
                if (u != null && (u.getRole() == Role.PELAJAR || u.getRole() == Role.SEKRETARIS)) {
                    count++;
                }
            }
        }
        return count;
    }
}
