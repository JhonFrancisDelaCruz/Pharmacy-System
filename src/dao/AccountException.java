package dao;

/** A rule of the account system was broken. The message is safe to show to the user. */
public class AccountException extends Exception {

    // Creates an account-related exception with a user-readable message.
    public AccountException(String message) {
        super(message);
    }
}
