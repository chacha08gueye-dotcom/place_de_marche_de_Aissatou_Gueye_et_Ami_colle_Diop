package sn.isep.util;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class PasswordHasher {
    private static final String ALGORITHM = "PBKDF2WithHmacSHA256";
    private static final String PREFIX = "pbkdf2-sha256";
    private static final int ITERATIONS = 600_000;
    private static final int SALT_LENGTH = 16;
    private static final int HASH_LENGTH = 32;

    private final SecureRandom secureRandom = new SecureRandom();

    public String hacher(char[] motDePasse) {
        if (motDePasse == null || motDePasse.length == 0) {
            throw new IllegalArgumentException("Le mot de passe est obligatoire.");
        }

        byte[] sel = new byte[SALT_LENGTH];
        secureRandom.nextBytes(sel);
        byte[] empreinte = calculerEmpreinte(motDePasse, sel, ITERATIONS);
        return PREFIX + "$" + ITERATIONS + "$"
                + Base64.getEncoder().encodeToString(sel) + "$"
                + Base64.getEncoder().encodeToString(empreinte);
    }

    public boolean verifier(char[] motDePasse, String hashStocke) {
        if (motDePasse == null || motDePasse.length == 0 || hashStocke == null) {
            return false;
        }

        String[] parties = hashStocke.split("\\$", -1);
        if (parties.length != 4 || !PREFIX.equals(parties[0])) {
            return false;
        }

        try {
            int iterations = Integer.parseInt(parties[1]);
            byte[] sel = Base64.getDecoder().decode(parties[2]);
            byte[] hashAttendu = Base64.getDecoder().decode(parties[3]);
            if (iterations < 1 || iterations > ITERATIONS
                    || sel.length != SALT_LENGTH
                    || hashAttendu.length != HASH_LENGTH) {
                return false;
            }

            byte[] hashRecu = calculerEmpreinte(motDePasse, sel, iterations);
            return MessageDigest.isEqual(hashAttendu, hashRecu);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    private byte[] calculerEmpreinte(char[] motDePasse, byte[] sel,
            int iterations) {
        PBEKeySpec spec = new PBEKeySpec(
                motDePasse, sel, iterations, HASH_LENGTH * Byte.SIZE);
        try {
            SecretKeyFactory factory = SecretKeyFactory.getInstance(ALGORITHM);
            return factory.generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(
                    "Le hachage PBKDF2 n'est pas disponible.", e);
        } finally {
            spec.clearPassword();
        }
    }
}
