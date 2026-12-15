package sn.isep.util;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class PasswordHasherTest {
    @Test
    void hachageUtiliseUnSelEtVerifieLeMotDePasse() {
        PasswordHasher hasher = new PasswordHasher();
        char[] motDePasse = "mot-de-passe-test".toCharArray();

        String premierHash = hasher.hacher(motDePasse);
        String secondHash = hasher.hacher(motDePasse);

        assertNotEquals(premierHash, secondHash);
        assertTrue(hasher.verifier(motDePasse, premierHash));
        assertFalse(hasher.verifier(
                "mauvais-mot-de-passe".toCharArray(), premierHash));
        assertFalse(hasher.verifier(motDePasse, "hash-invalide"));
    }
}
