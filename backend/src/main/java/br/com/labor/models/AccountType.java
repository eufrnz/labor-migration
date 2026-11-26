package br.com.labor.models;

/** The two kinds of account (legacy guards {@code web} and {@code empresa}). */
public enum AccountType {
    WORKER,
    COMPANY;

    public String role() {
        return "ROLE_" + name();
    }
}
