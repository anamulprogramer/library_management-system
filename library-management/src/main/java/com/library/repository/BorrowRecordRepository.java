package com.library.repository;

import com.library.model.BorrowRecord;

import java.util.*;
import java.util.stream.Collectors;

public class BorrowRecordRepository {
    private final Map<String, BorrowRecord> records = new HashMap<>();

    public void save(BorrowRecord record) {
        if (record == null) throw new IllegalArgumentException("Record cannot be null");
        records.put(record.getRecordId(), record);
    }

    public Optional<BorrowRecord> findById(String recordId) {
        return Optional.ofNullable(records.get(recordId));
    }

    public List<BorrowRecord> findAll() {
        return new ArrayList<>(records.values());
    }

    public List<BorrowRecord> findByMemberId(String memberId) {
        return records.values().stream()
                .filter(r -> r.getMemberId().equals(memberId))
                .collect(Collectors.toList());
    }

    public List<BorrowRecord> findByBookIsbn(String isbn) {
        return records.values().stream()
                .filter(r -> r.getBookIsbn().equals(isbn))
                .collect(Collectors.toList());
    }

    public List<BorrowRecord> findActiveBorrows() {
        return records.values().stream()
                .filter(r -> r.getStatus() == BorrowRecord.BorrowStatus.BORROWED
                        || r.getStatus() == BorrowRecord.BorrowStatus.OVERDUE)
                .collect(Collectors.toList());
    }

    public List<BorrowRecord> findActiveBorrowsByMember(String memberId) {
        return findActiveBorrows().stream()
                .filter(r -> r.getMemberId().equals(memberId))
                .collect(Collectors.toList());
    }

    public Optional<BorrowRecord> findActiveBorrowByMemberAndBook(String memberId, String isbn) {
        return findActiveBorrows().stream()
                .filter(r -> r.getMemberId().equals(memberId) && r.getBookIsbn().equals(isbn))
                .findFirst();
    }

    public List<BorrowRecord> findOverdueRecords() {
        return records.values().stream()
                .filter(BorrowRecord::isOverdue)
                .collect(Collectors.toList());
    }

    public int countActiveBorrowsByMember(String memberId) {
        return (int) findActiveBorrows().stream()
                .filter(r -> r.getMemberId().equals(memberId))
                .count();
    }

    public int count() {
        return records.size();
    }

    public void clear() {
        records.clear();
    }
}
