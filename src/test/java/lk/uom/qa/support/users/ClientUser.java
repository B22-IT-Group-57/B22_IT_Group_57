package lk.uom.qa.support.users;

/** A client account that a test registered for itself. */
public record ClientUser(long id, String username, String password) { }
