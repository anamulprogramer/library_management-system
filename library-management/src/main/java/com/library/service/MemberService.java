package com.library.service;

import com.library.exception.LibraryException;
import com.library.model.Member;
import com.library.repository.MemberRepository;

import java.util.List;
import java.util.Optional;

public class MemberService {
    private final MemberRepository memberRepository;

    public MemberService(MemberRepository memberRepository) {
        this.memberRepository = memberRepository;
    }

    public Member registerMember(String memberId, String name, String email, String phone,
                                  Member.MembershipType membershipType) {
        Optional<Member> existing = memberRepository.findByEmail(email);
        if (existing.isPresent()) {
            throw new LibraryException("A member already exists with email: " + email);
        }
        Member member = new Member(memberId, name, email, phone, membershipType);
        memberRepository.addMember(member);
        return member;
    }

    public Member getMemberById(String memberId) {
        return memberRepository.findById(memberId);
    }

    public List<Member> getAllMembers() {
        return memberRepository.findAll();
    }

    public List<Member> searchByName(String name) {
        return memberRepository.findByName(name);
    }

    public Optional<Member> findByEmail(String email) {
        return memberRepository.findByEmail(email);
    }

    public List<Member> getActiveMembers() {
        return memberRepository.findActiveMembers();
    }

    public Member updateMember(String memberId, String newName, String newPhone,
                                Member.MembershipType newType) {
        Member member = memberRepository.findById(memberId);
        if (newName != null && !newName.trim().isEmpty()) member.setName(newName);
        if (newPhone != null) member.setPhone(newPhone);
        if (newType != null) member.setMembershipType(newType);
        memberRepository.updateMember(member);
        return member;
    }

    public void deactivateMember(String memberId) {
        Member member = memberRepository.findById(memberId);
        member.setActive(false);
        memberRepository.updateMember(member);
    }

    public void activateMember(String memberId) {
        Member member = memberRepository.findById(memberId);
        member.setActive(true);
        memberRepository.updateMember(member);
    }

    public int getTotalMemberCount() {
        return memberRepository.count();
    }
}
