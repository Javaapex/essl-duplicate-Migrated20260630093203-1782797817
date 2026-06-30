package com.example.project.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import java.time.LocalDate;
import java.time.Period;

public class UserTest {

    private User user;

    @BeforeEach
    public void setup() {
        user = new User();
    }

    @Test
    public void testGetAgeNullDob() {
        user.setDob(null);
        assertNull(user.getAge());
    }

    @Test
    public void testGetAgeValidDob() {
        user.setDob(LocalDate.of(1990, 1, 1));
        int age = Period.between(user.getDob(), LocalDate.now()).getYears();
        assertEquals(age, user.getAge());
    }

    @Test
    public void testGetAgeEdgeCaseDobToday() {
        user.setDob(LocalDate.now());
        assertEquals(0, user.getAge());
    }

    @Test
    public void testGetAgeEdgeCaseDobFuture() {
        user.setDob(LocalDate.now().plusDays(1));
        assertEquals(-1, user.getAge());
    }

    @Test
    public void testGetAgeEdgeCaseDobPast() {
        user.setDob(LocalDate.now().minusDays(1));
        int age = Period.between(user.getDob(), LocalDate.now()).getYears();
        assertEquals(age, user.getAge());
    }

    @Test
    public void testSetGetId() {
        Long id = 1L;
        user.setId(id);
        assertEquals(id, user.getId());
    }

    @Test
    public void testSetGetFirstname() {
        String firstname = "John";
        user.setFirstname(firstname);
        assertEquals(firstname, user.getFirstname());
    }

    @Test
    public void testSetGetLastname() {
        String lastname = "Doe";
        user.setLastname(lastname);
        assertEquals(lastname, user.getLastname());
    }

    @Test
    public void testSetGetEmail() {
        String email = "john.doe@example.com";
        user.setEmail(email);
        assertEquals(email, user.getEmail());
    }

    @Test
    public void testSetGetDob() {
        LocalDate dob = LocalDate.of(1990, 1, 1);
        user.setDob(dob);
        assertEquals(dob, user.getDob());
    }

    @Test
    public void testSetGetPassword() {
        String password = "password";
        user.setPassword(password);
        assertEquals(password, user.getPassword());
    }

    @Test
    public void testSetGetPhone() {
        String phone = "1234567890";
        user.setPhone(phone);
        assertEquals(phone, user.getPhone());
    }

    @Test
    public void testSetGetAddress() {
        String address = "123 Main St";
        user.setAddress(address);
        assertEquals(address, user.getAddress());
    }
}