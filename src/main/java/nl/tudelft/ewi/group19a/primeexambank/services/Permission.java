package nl.tudelft.ewi.group19a.primeexambank.services;

/**
 * Enumerator for different permission levels
 * RESTRICTED - Action not allowed for the user
 * READ - Only viewing is allowed for the user
 * WRITE - Viewing and editing is allowed for the user
 */
public enum Permission {
    NOUSER,
    RESTRICTED,
    READ,
    WRITE
}
