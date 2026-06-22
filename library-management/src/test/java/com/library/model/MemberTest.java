package com.library.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Member Model Tests")
class MemberTest {

    private Member member;

    @BeforeEach
    void setUp() {
        member = new Member("M001", "Rahim Uddin", "rahim@example.com", "01711000001",
                Member.MembershipType.STANDARD);
    }

    @Test
    @DisplayName("Should create a valid member")
    void testMemberCreation() {
        assertEquals("M001", member.getMemberId());
        assertEquals("Rahim Uddin", member.getName());
        assertEquals("rahim@example.com", member.getEmail());
        assertEquals("01711000001", member.getPhone());
        assertEquals(Member.MembershipType.STANDARD, member.getMembershipType());
        assertTrue(member.isActive());
        assertNotNull(member.getRegistrationDate());
    }

    @Test
    @DisplayName("Default membership type is BASIC when null")
    void testDefaultMembershipType() {
        Member basicMember = new Member("M002", "Test User", "test@example.com", "00000", null);
        assertEquals(Member.MembershipType.BASIC, basicMember.getMembershipType());
    }

    @Test
    @DisplayName("Should throw exception for blank member ID")
    void testBlankMemberId() {
        assertThrows(IllegalArgumentException.class,
                () -> new Member("", "Name", "email@test.com", "123", Member.MembershipType.BASIC));
    }

    @Test
    @DisplayName("Should throw exception for invalid email")
    void testInvalidEmail() {
        assertThrows(IllegalArgumentException.class,
                () -> new Member("M001", "Name", "notanemail", "123", Member.MembershipType.BASIC));
    }

    @Test
    @DisplayName("BASIC membership allows 2 books")
    void testBasicBooksLimit() {
        Member basic = new Member("B001", "Basic User", "basic@test.com", "", Member.MembershipType.BASIC);
        assertEquals(2, basic.getMaxBooksAllowed());
    }

    @Test
    @DisplayName("STANDARD membership allows 5 books")
    void testStandardBooksLimit() {
        assertEquals(5, member.getMaxBooksAllowed());
    }

    @Test
    @DisplayName("PREMIUM membership allows 10 books")
    void testPremiumBooksLimit() {
        Member premium = new Member("P001", "Premium User", "premium@test.com", "", Member.MembershipType.PREMIUM);
        assertEquals(10, premium.getMaxBooksAllowed());
    }

    @Test
    @DisplayName("Should deactivate and activate member")
    void testActiveStatus() {
        member.setActive(false);
        assertFalse(member.isActive());
        member.setActive(true);
        assertTrue(member.isActive());
    }

    @Test
    @DisplayName("Should update name")
    void testSetName() {
        member.setName("Karim Hossain");
        assertEquals("Karim Hossain", member.getName());
    }

    @Test
    @DisplayName("Setting blank name should throw exception")
    void testSetBlankName() {
        assertThrows(IllegalArgumentException.class, () -> member.setName("  "));
    }

    @Test
    @DisplayName("Members with same ID should be equal")
    void testEquality() {
        Member member2 = new Member("M001", "Different Name", "other@example.com", "999",
                Member.MembershipType.PREMIUM);
        assertEquals(member, member2);
    }
}
