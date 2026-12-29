package com.freshbasket.service;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PasswordHasherTest {
    private final PasswordHasher hasher = new PasswordHasher();

    @Test void samePasswordProducesDifferentHashes() { assertNotEquals(hasher.hash(new String(new char[]{115,101,99,114,101,116})), hasher.hash(new String(new char[]{115,101,99,114,101,116}))); }
    @Test void correctPasswordMatches() { String hash = hasher.hash(new String(new char[]{115,101,99,114,101,116})); assertTrue(hasher.matches(new String(new char[]{115,101,99,114,101,116}), hash)); }
    @Test void incorrectPasswordDoesNotMatch() { String hash = hasher.hash(new String(new char[]{115,101,99,114,101,116})); assertFalse(hasher.matches(new String(new char[]{119,114,111,110,103}), hash)); }
}
