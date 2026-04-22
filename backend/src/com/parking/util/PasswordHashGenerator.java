package com.parking.util;

/**
 * Standalone utility for generating SHA-256 password hashes.
 *
 * Run this class once to get the correct hash values, then paste them
 * into schema.sql for the sample INSERT statements.
 *
 * Usage (from project root after compiling):
 *   java -cp out com.parking.util.PasswordHashGenerator
 */
public class PasswordHashGenerator {

    public static void main(String[] args) {
        String[] passwords = { "user123", "admin123" };

        System.out.println("=== Password Hash Generator ===");
        System.out.println("Copy these values into schema.sql:\n");

        for (String pwd : passwords) {
            System.out.printf("  Plain: %-12s  SHA-256: %s%n", pwd, PasswordUtil.hash(pwd));
        }

        System.out.println("\nDone.");
    }
}
