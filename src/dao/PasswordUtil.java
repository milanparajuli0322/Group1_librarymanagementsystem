package dao;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class PasswordUtil
{
    private static final int ITERATIONS = 600000;
    private static final int KEY_LENGTH = 256;
    private static final int SALT_LENGTH = 16;
    private static final int MAX_ITERATIONS = 2000000;

    private static final SecureRandom RANDOM = new SecureRandom();

    private PasswordUtil()
    {
    }

    public static String hashPassword(String password)
    {
        if (password == null || password.isEmpty())
        {
            throw new IllegalArgumentException("Password cannot be empty.");
        }

        byte[] salt = new byte[SALT_LENGTH];
        RANDOM.nextBytes(salt);

        byte[] hash = generateHash(password, salt, ITERATIONS);

        return "PBKDF2$"
                + ITERATIONS + "$"
                + Base64.getEncoder().encodeToString(salt) + "$"
                + Base64.getEncoder().encodeToString(hash);
    }

    public static boolean verifyPassword(String password, String storedPassword)
    {
        if (password == null || storedPassword == null)
        {
            return false;
        }

        try
        {
            String[] parts = storedPassword.split("\\$");

            if (parts.length != 4 || !parts[0].equalsIgnoreCase("PBKDF2"))
            {
                return false;
            }

            int iterations = Integer.parseInt(parts[1]);

            if (iterations < 1 || iterations > MAX_ITERATIONS)
            {
                return false;
            }

            byte[] salt = Base64.getDecoder().decode(parts[2]);
            byte[] expectedHash = Base64.getDecoder().decode(parts[3]);

            if (salt.length != SALT_LENGTH || expectedHash.length != KEY_LENGTH / 8)
            {
                return false;
            }

            byte[] actualHash = generateHash(password, salt, iterations);

            return MessageDigest.isEqual(expectedHash, actualHash);
        }
        catch (Exception e)
        {
            return false;
        }
    }

    private static byte[] generateHash(String password, byte[] salt, int iterations)
    {
        PBEKeySpec spec = new PBEKeySpec(
                password.toCharArray(),
                salt,
                iterations,
                KEY_LENGTH
        );

        try
        {
            SecretKeyFactory factory =
                    SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");

            return factory.generateSecret(spec).getEncoded();
        }
        catch (Exception e)
        {
            throw new RuntimeException("Password hashing failed.", e);
        }
        finally
        {
            spec.clearPassword();
        }
    }

    public static boolean isHashed(String password)
    {
        if (password == null)
        {
            return false;
        }

        String[] parts = password.split("\\$");

        if (parts.length != 4 || !parts[0].equalsIgnoreCase("PBKDF2"))
        {
            return false;
        }

        try
        {
            int iterations = Integer.parseInt(parts[1]);
            byte[] salt = Base64.getDecoder().decode(parts[2]);
            byte[] hash = Base64.getDecoder().decode(parts[3]);

            return iterations >= 1
                    && iterations <= MAX_ITERATIONS
                    && salt.length == SALT_LENGTH
                    && hash.length == KEY_LENGTH / 8;
        }
        catch (Exception e)
        {
            return false;
        }
    }
}
