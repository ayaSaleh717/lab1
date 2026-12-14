package com.bootcamp.onlineschool.util;

import java.util.Locale;

/**
 * Small helpers for working with e-mail addresses.
 */
public final class EmailUtils {

    private EmailUtils() {
    }

    /**
     * Extract the domain part of an e-mail address (the text after the last '@'), lower-cased.
     *
     * @param email the e-mail address (may be null)
     * @return the lower-cased domain, or null if the address is null or has no '@'
     */
    public static String domainOf(String email) {
        if (email == null) {
            return null;
        }
        int at = email.lastIndexOf('@');
        if (at < 0 || at == email.length() - 1) {
            return null;
        }
        return email.substring(at + 1).trim().toLowerCase(Locale.ROOT);
    }
}
