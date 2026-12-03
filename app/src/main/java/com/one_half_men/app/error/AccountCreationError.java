package com.one_half_men.app.error;

import com.one_half_men.app.ToText;

/** Thrown when an issue occurs during the account creation progress */
public abstract sealed class AccountCreationError extends Throwable implements ToText {
    public static final class UsernameTaken extends AccountCreationError {
        @Override
        public String toText() {
            return "Username is already taken";
        }
    }

    public static final class UsernameInvalid extends AccountCreationError {
        @Override
        public String toText() {
            return "Invalid username";
        }
    }

    public static final class PasswordInvalid extends AccountCreationError {
        @Override
        public String toText() {
            return "Invalid password. Valid passwords have at least 8 characters";
        }
    }
}
