package com.sgi.inventory.web;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Protection against cross-site request forgery (CSRF). Each session gets a random
 * token that every POST form must send back in the hidden field {@value #PARAMETER}.
 */
public final class CsrfToken {

    /** Session attribute that holds the token; the views read it as {@code sessionScope.csrfToken}. */
    public static final String SESSION_ATTRIBUTE = "csrfToken";
    /** Name of the hidden form field that carries the token. */
    public static final String PARAMETER = "_csrf";

    private static final int TOKEN_BYTES = 32;
    private static final SecureRandom RANDOM = new SecureRandom();

    private CsrfToken() {
    }

    /**
     * Returns the token of the session, creating it the first time.
     *
     * @param session the user session
     * @return the token
     */
    public static String getOrCreate(HttpSession session) {
        String token = (String) session.getAttribute(SESSION_ATTRIBUTE);
        if (token == null) {
            byte[] bytes = new byte[TOKEN_BYTES];
            RANDOM.nextBytes(bytes);
            token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
            session.setAttribute(SESSION_ATTRIBUTE, token);
        }
        return token;
    }

    /**
     * Checks that the request carries the token of its session.
     *
     * @param request the POST request
     * @return {@code true} only if the session exists and both tokens are equal
     */
    public static boolean isValid(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return false;
        }
        String expected = (String) session.getAttribute(SESSION_ATTRIBUTE);
        String received = request.getParameter(PARAMETER);
        if (expected == null || received == null) {
            return false;
        }
        // Constant-time comparison, so the response time does not reveal the token.
        return MessageDigest.isEqual(
                expected.getBytes(StandardCharsets.UTF_8),
                received.getBytes(StandardCharsets.UTF_8));
    }
}
