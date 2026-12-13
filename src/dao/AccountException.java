package dao;

/** A rule of the account system was broken. The message is safe to show to the user. */
public class AccountException extends Exception {

    public AccountException(String message) {
        super(message);
    }
}
