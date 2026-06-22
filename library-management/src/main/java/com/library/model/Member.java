package com.library.model;

import java.time.LocalDate;
import java.util.Objects;

public class Member {
    private String memberId;
    private String name;
    private String email;
    private String phone;
    private LocalDate registrationDate;
    private MembershipType membershipType;
    private boolean active;

    public enum MembershipType {
        BASIC(2),
        STANDARD(5),
        PREMIUM(10);

        private final int maxBooks;
        MembershipType(int maxBooks) { this.maxBooks = maxBooks; }
        public int getMaxBooks() { return maxBooks; }
    }

    public Member(String memberId, String name, String email, String phone, MembershipType membershipType) {
        if (memberId == null || memberId.trim().isEmpty()) throw new IllegalArgumentException("Member ID cannot be empty");
        if (name == null || name.trim().isEmpty()) throw new IllegalArgumentException("Name cannot be empty");
        if (email == null || !email.contains("@")) throw new IllegalArgumentException("Invalid email address");

        this.memberId = memberId.trim();
        this.name = name.trim();
        this.email = email.trim();
        this.phone = phone;
        this.membershipType = membershipType != null ? membershipType : MembershipType.BASIC;
        this.registrationDate = LocalDate.now();
        this.active = true;
    }

    public String getMemberId() { return memberId; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public LocalDate getRegistrationDate() { return registrationDate; }
    public MembershipType getMembershipType() { return membershipType; }
    public boolean isActive() { return active; }
    public int getMaxBooksAllowed() { return membershipType.getMaxBooks(); }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) throw new IllegalArgumentException("Name cannot be empty");
        this.name = name.trim();
    }
    public void setEmail(String email) {
        if (email == null || !email.contains("@")) throw new IllegalArgumentException("Invalid email");
        this.email = email.trim();
    }
    public void setPhone(String phone) { this.phone = phone; }
    public void setMembershipType(MembershipType type) { this.membershipType = type; }
    public void setActive(boolean active) { this.active = active; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Member)) return false;
        Member member = (Member) o;
        return Objects.equals(memberId, member.memberId);
    }

    @Override
    public int hashCode() { return Objects.hash(memberId); }

    @Override
    public String toString() {
        return String.format("Member{id='%s', name='%s', email='%s', type=%s, active=%s}",
                memberId, name, email, membershipType, active);
    }
}
