package controller;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class LoginSecurityManager
{
    private static final int MAX_ATTEMPTS = 10;
    private static final long LOCK_TIME = 5 * 60 * 1000;

    private static class LoginAttempt
    {
        int failedAttempts = 0;
        long lockUntil = 0;
    }

    private final Map<String, LoginAttempt> attempts = new HashMap<>();

    private String normalizeUsername(String username)
    {
        return username.trim().toLowerCase(Locale.ROOT);
    }

    public boolean isLocked(String username)
    {
        if(username == null || username.trim().isEmpty())
        {
            return false;
        }

        LoginAttempt attempt = attempts.get(normalizeUsername(username));

        if(attempt == null)
        {
            return false;
        }

        if(attempt.lockUntil > 0 && System.currentTimeMillis() >= attempt.lockUntil)
        {
            attempt.lockUntil = 0;
            attempt.failedAttempts = 0;
            return false;
        }

        return attempt.lockUntil > 0;
    }

    public void recordFailedAttempt(String username)
    {
        if(username == null || username.trim().isEmpty())
        {
            return;
        }

        String key = normalizeUsername(username);

        LoginAttempt attempt = attempts.computeIfAbsent(key, k -> new LoginAttempt());

        attempt.failedAttempts++;

        if(attempt.failedAttempts >= MAX_ATTEMPTS)
        {
            attempt.lockUntil = System.currentTimeMillis() + LOCK_TIME;
        }
    }

    public void recordSuccessfulLogin(String username)
    {
        if(username != null && !username.trim().isEmpty())
        {
            attempts.remove(normalizeUsername(username));
        }
    }

    public long getRemainingLockTime(String username)
    {
        if(username == null || username.trim().isEmpty())
        {
            return 0;
        }

        LoginAttempt attempt = attempts.get(normalizeUsername(username));

        if(attempt == null || attempt.lockUntil == 0)
        {
            return 0;
        }

        long remaining = attempt.lockUntil - System.currentTimeMillis();

        return remaining > 0 ? (remaining + 999) / 1000 : 0;
    }
}
