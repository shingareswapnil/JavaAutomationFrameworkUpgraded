package com.automation.framework.utils;

import com.github.javafaker.Faker;

import java.util.Locale;

/**
 * Generates realistic fake test data using JavaFaker.
 * Replaces manual random string generators.
 *
 * Usage:
 *   String email = TestDataGenerator.email();
 *   String phone = TestDataGenerator.phoneNumber();
 *   String name  = TestDataGenerator.fullName();
 */
public class TestDataGenerator {

    private static final Faker faker = new Faker(Locale.ENGLISH);

    private TestDataGenerator() {}

    public static String firstName()    { return faker.name().firstName(); }
    public static String lastName()     { return faker.name().lastName(); }
    public static String fullName()     { return faker.name().fullName(); }
    public static String email()        { return faker.internet().emailAddress(); }
    public static String password()     { return faker.internet().password(8, 16, true, true); }
    public static String phoneNumber()  { return faker.phoneNumber().cellPhone(); }
    public static String address()      { return faker.address().fullAddress(); }
    public static String city()         { return faker.address().city(); }
    public static String zipCode()      { return faker.address().zipCode(); }
    public static String companyName()  { return faker.company().name(); }
    public static String uuid()         { return faker.internet().uuid(); }

    /** Random alphanumeric string of given length. */
    public static String alphanumeric(int length) {
        return faker.regexify("[A-Za-z0-9]{" + length + "}");
    }

    /** Random numeric string of given length. */
    public static String numeric(int length) {
        return faker.regexify("[0-9]{" + length + "}");
    }

    /** Random alphabetic string of given length. */
    public static String alphabetic(int length) {
        return faker.regexify("[A-Za-z]{" + length + "}");
    }

    /** Random integer between min (inclusive) and max (exclusive). */
    public static int randomInt(int min, int max) {
        return faker.number().numberBetween(min, max);
    }
}
