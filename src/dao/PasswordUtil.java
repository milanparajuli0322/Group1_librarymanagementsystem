package dao;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class PasswordUtil
{
    private static final int ITERATIONS = 600000;
    private static final int KEY_LENGTH = 256;
    private static final int SALT_LENGTH = 16;
    private static final int MAX_ITERATIONS = 2000000;
    private static final int MAX_ENCODED_LENGTH = 256;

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

        byte[] digest = generateHash(password, salt, ITERATIONS);

        try
        {
            return "PBKDF2$"
                    + ITERATIONS + "$"
                    + Base64.getEncoder().encodeToString(salt) + "$"
                    + Base64.getEncoder().encodeToString(digest);
        }
        finally
        {
            Arrays.fill(salt, (byte) 0);
            Arrays.fill(digest, (byte) 0);
        }
    }

    public static boolean verifyPassword(String password, String storedPassword)
    {
        if (password == null || storedPassword == null
                || storedPassword.length() > MAX_ENCODED_LENGTH)
        {
            return false;
        }

        byte[] salt = null;
        byte[] expected = null;
        byte[] produced = null;

        try
        {
            String[] parts = storedPassword.split("\\$", -1);

            if (parts.length != 4 || !parts[0].equalsIgnoreCase("PBKDF2"))
            {
                return false;
            }

            int iterations = Integer.parseInt(parts[1]);

            if (iterations < 1 || iterations > MAX_ITERATIONS)
            {
                return false;
            }

            salt = Base64.getDecoder().decode(parts[2]);
            expected = Base64.getDecoder().decode(parts[3]);

            if (salt.length != SALT_LENGTH || expected.length != KEY_LENGTH / 8)
            {
                return false;
            }

            produced = generateHash(password, salt, iterations);

            return MessageDigest.isEqual(expected, produced);
        }
        catch (Exception ignored)
        {
            return false;
        }
        finally
        {
            wipe(salt);
            wipe(expected);
            wipe(produced);
        }
    }

    private static void wipe(byte[] buffer)
    {
        if (buffer != null)
        {
            Arrays.fill(buffer, (byte) 0);
        }
    }

    private static byte[] generateHash(
            String password, byte[] salt, int iterations)
    {
        char[] chars = password.toCharArray();
        PBEKeySpec spec = new PBEKeySpec(chars, salt, iterations, KEY_LENGTH);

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
            Arrays.fill(chars, '\0');
        }
    }

    public static boolean isHashed(String password)
    {
        if (password == null || password.length() > MAX_ENCODED_LENGTH)
        {
            return false;
        }

        try
        {
            String[] parts = password.split("\\$", -1);

            if (parts.length != 4 || !parts[0].equalsIgnoreCase("PBKDF2"))
            {
                return false;
            }

            int iterations = Integer.parseInt(parts[1]);
            byte[] salt = Base64.getDecoder().decode(parts[2]);
            byte[] hash = Base64.getDecoder().decode(parts[3]);

            try
            {
                return iterations >= 1
                        && iterations <= MAX_ITERATIONS
                        && salt.length == SALT_LENGTH
                        && hash.length == KEY_LENGTH / 8;
            }
            finally
            {
                wipe(salt);
                wipe(hash);
            }
        }
        catch (Exception e)
        {
            return false;
        }
    }
}
