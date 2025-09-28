package com.example.taskapi.util;

import java.util.Set;

/**
 * Very basic validator to reduce risk:
 * - only allow commands that start with a whitelisted program
 * - disallow metacharacters like ; & | > < ` $ \
 *
 * NOTE: This is NOT foolproof. For production use a safer execution mechanism (e.g. containers, CRI).
 */
public class CommandValidator {
    private static final Set<String> ALLOWED = Set.of("echo","date","ls","pwd","uname","cat","whoami");

    public static boolean isSafe(String cmd) {
        if (cmd == null || cmd.isBlank()) return false;
        String trimmed = cmd.trim();
        // disallow dangerous chars
        if (trimmed.contains(";") || trimmed.contains("&&") || trimmed.contains("|") ||
            trimmed.contains(">") || trimmed.contains("<") || trimmed.contains("`") ||
            trimmed.contains("$") || trimmed.contains("\\") ) {
            return false;
        }
        String[] parts = trimmed.split("\\s+");
        String prog = parts[0];
        return ALLOWED.contains(prog);
    }
}
