
package controller;

import java.util.HashMap;
import java.util.Map;

public class LoginSecurityManager
{
    private static final int MAX_ATTEMPTS = 5;
    private static final long LOCK_TIME = 5 * 60 * 1000;

    private static class LoginAttempt
    {
        int failedAttempts = 0;
        long lockUntil = 0;
    }

    private final Map<String, LoginAttempt> attempts = new HashMap<>();

    public boolean isLocked(String username)
    {
        LoginAttempt attempt = attempts.get(username.toLowerCase());

        if(attempt == null)
        {
            return false;
        }

        if(System.currentTimeMillis() >= attempt.lockUntil)
        {
            attempt.lockUntil = 0;
            attempt.failedAttempts = 0;
            return false;
        }

        return attempt.lockUntil > 0;
    }

    public void recordFailedAttempt(String username)
    {
        String key = username.toLowerCase();

        LoginAttempt attempt = attempts.computeIfAbsent(
                key, k -> new LoginAttempt());

        attempt.failedAttempts++;

        if(attempt.failedAttempts >= MAX_ATTEMPTS)
        {
            attempt.lockUntil = System.currentTimeMillis() + LOCK_TIME;
        }
    }

    public void recordSuccessfulLogin(String username)
    {
        attempts.remove(username.toLowerCase());
    }

    public long getRemainingLockTime(String username)
    {
        LoginAttempt attempt = attempts.get(username.toLowerCase());

        if(attempt == null || attempt.lockUntil == 0)
        {
            return 0;
        }

        return Math.max(0,
                (attempt.lockUntil - System.currentTimeMillis()) / 1000);
    }
}
