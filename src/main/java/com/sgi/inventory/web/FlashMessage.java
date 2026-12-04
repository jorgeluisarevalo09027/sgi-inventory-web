package com.sgi.inventory.web;

import java.io.Serializable;

/**
 * A one-time message shown after a redirect (Post/Redirect/Get). It is stored in
 * the {@link jakarta.servlet.http.HttpSession} and removed by the view once shown.
 */
public final class FlashMessage implements Serializable {

    /** Session attribute that holds the pending message. */
    public static final String SESSION_ATTRIBUTE = "flash";

    private static final long serialVersionUID = 1L;
    private static final String TYPE_SUCCESS = "success";
    private static final String TYPE_ERROR = "error";

    /** Kind of message: {@code "success"} or {@code "error"}. */
    private final String type;
    /** Text shown to the user. */
    private final String text;

    private FlashMessage(String type, String text) {
        this.type = type;
        this.text = text;
    }

    /**
     * Creates a confirmation message.
     *
     * @param text message shown to the user
     * @return the message
     */
    public static FlashMessage success(String text) {
        return new FlashMessage(TYPE_SUCCESS, text);
    }

    /**
     * Creates an error message.
     *
     * @param text message shown to the user
     * @return the message
     */
    public static FlashMessage error(String text) {
        return new FlashMessage(TYPE_ERROR, text);
    }

    /**
     * Returns the type of message, used by the view to pick the style.
     *
     * @return {@code "success"} or {@code "error"}
     */
    public String getType() {
        return type;
    }

    /**
     * Returns the text shown to the user.
     *
     * @return the message text
     */
    public String getText() {
        return text;
    }
}
