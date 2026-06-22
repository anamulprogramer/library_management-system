package com.library.repository;

import com.library.model.Member;
import com.library.exception.LibraryException;
import com.library.exception.MemberNotFoundException;

import java.util.*;
import java.util.stream.Collectors;

public class MemberRepository {
    private final Map<String, Member> members = new HashMap<>();

    public void addMember(Member member) {
        if (member == null) throw new IllegalArgumentException("Member cannot be null");
        if (members.containsKey(member.getMemberId())) {
            throw new LibraryException("Member already exists with ID: " + member.getMemberId());
        }
        members.put(member.getMemberId(), member);
    }

    public Member findById(String memberId) {
        if (memberId == null || memberId.trim().isEmpty()) throw new IllegalArgumentException("Member ID cannot be null");
        Member member = members.get(memberId.trim());
        if (member == null) throw new MemberNotFoundException(memberId);
        return member;
    }

    public Optional<Member> findByIdOptional(String memberId) {
        return Optional.ofNullable(members.get(memberId));
    }

    public List<Member> findAll() {
        return new ArrayList<>(members.values());
    }

    public List<Member> findByName(String name) {
        if (name == null) return Collections.emptyList();
        String lower = name.toLowerCase();
        return members.values().stream()
                .filter(m -> m.getName().toLowerCase().contains(lower))
                .collect(Collectors.toList());
    }

    public Optional<Member> findByEmail(String email) {
        if (email == null) return Optional.empty();
        return members.values().stream()
                .filter(m -> m.getEmail().equalsIgnoreCase(email))
                .findFirst();
    }

    public List<Member> findActiveMembers() {
        return members.values().stream()
                .filter(Member::isActive)
                .collect(Collectors.toList());
    }

    public void updateMember(Member member) {
        if (!members.containsKey(member.getMemberId())) throw new MemberNotFoundException(member.getMemberId());
        members.put(member.getMemberId(), member);
    }

    public void removeMember(String memberId) {
        if (!members.containsKey(memberId)) throw new MemberNotFoundException(memberId);
        members.remove(memberId);
    }

    public boolean existsById(String memberId) {
        return members.containsKey(memberId);
    }

    public int count() {
        return members.size();
    }

    public void clear() {
        members.clear();
    }
}
