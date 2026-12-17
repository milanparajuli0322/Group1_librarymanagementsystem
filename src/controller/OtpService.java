package controller;

import java.security.SecureRandom;

public class OtpService
{
    private static final long EXPIRY_MS = 5 * 60 * 1000;
    private static final int MAX_ATTEMPTS = 3;
    private static final SecureRandom RANDOM = new SecureRandom();

    private String code;
    private long expiresAt;
    private int attemptsLeft;

    public String sendOtp(String toEmail)
    {
        String newCode = String.format("%06d", RANDOM.nextInt(1_000_000));

        String error = Mailer.send(
                toEmail,
                "LIBRA verification code",
                "Your LIBRA verification code is " + newCode
                        + ". It expires in 5 minutes. If you did not request it, ignore this email."
        );

        if (error != null)
        {
            return error;
        }

        code = newCode;
        expiresAt = System.currentTimeMillis() + EXPIRY_MS;
        attemptsLeft = MAX_ATTEMPTS;
        return null;
    }

    public String verify(String entered)
    {
        if (code == null)
        {
            return "Please request a code first.";
        }

        if (System.currentTimeMillis() >= expiresAt)
        {
            code = null;
            return "The code has expired. Please request a new one.";
        }

        if (entered != null && entered.trim().equals(code))
        {
            code = null;
            return null;
        }

        attemptsLeft--;

        if (attemptsLeft <= 0)
        {
            code = null;
            return "Too many wrong attempts. Please request a new code.";
        }

        return "Wrong code. Attempts left: " + attemptsLeft;
    }
}
