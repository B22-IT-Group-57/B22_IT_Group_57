package lk.uom.qa.support.users;

/** A client account that a test registered for itself, with the details the API returned. */
public record ClientUser(long id, String username, String password,
                         String fullName, String email, String registeredAt) { }
