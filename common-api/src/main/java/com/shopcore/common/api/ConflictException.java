package com.shopcore.common.api;

/** Kayit cakistiginda (ornegin tekrar eden username/email) firlatilir; ortak handler 409'a cevirir. */
public class ConflictException extends RuntimeException {

    private final String messageKey;
    private final Object[] args;

    public ConflictException(String messageKey, Object... args) {
        super(messageKey);
        this.messageKey = messageKey;
        this.args = args;
    }

    public String getMessageKey() { return messageKey; }

    public Object[] getArgs() { return args; }
}