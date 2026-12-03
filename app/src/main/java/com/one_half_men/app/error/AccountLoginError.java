package com.one_half_men.app.error;

import com.one_half_men.app.ToText;

/** Thrown when an issue occurs during the log in progress */
public abstract sealed class AccountLoginError extends Throwable implements ToText {
    public static final class NoAccountFoundError extends AccountLoginError {
        @Override
        public String toText() {
            return "Invalid username or password";
        }
    }

    public static final class WrongPasswordError extends AccountLoginError {
        @Override
        public String toText() {
            return "Invalid username or password";
        }
    }
}
