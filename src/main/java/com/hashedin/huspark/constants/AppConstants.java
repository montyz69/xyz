package com.hashedin.huspark.constants;

public class AppConstants {

    public static final String JWT_SECRET = "huspark_secret_key_change_in_production_use_environment_variable";
    public static final long JWT_EXPIRATION = 86400000;

    public static final String DEFAULT_PAGE_NUMBER = "0";
    public static final String DEFAULT_PAGE_SIZE = "10";
    public static final String DEFAULT_SORT_BY = "id";
    public static final String DEFAULT_SORT_DIRECTION = "asc";

    public static final String AUDIT_USER_REGISTRATION = "USER_REGISTRATION";
    public static final String AUDIT_USER_LOGIN = "USER_LOGIN";
    public static final String AUDIT_PROVIDER_REGISTRATION = "PROVIDER_REGISTRATION";
    public static final String AUDIT_PROVIDER_APPROVED = "PROVIDER_APPROVED";
    public static final String AUDIT_PROVIDER_REJECTED = "PROVIDER_REJECTED";
    public static final String AUDIT_USER_BLOCKED = "USER_BLOCKED";
    public static final String AUDIT_USER_UNBLOCKED = "USER_UNBLOCKED";
    public static final String AUDIT_BOOKING_CREATED = "BOOKING_CREATED";
    public static final String AUDIT_BOOKING_CANCELLED = "BOOKING_CANCELLED";
    public static final String AUDIT_PAYMENT_PROCESSED = "PAYMENT_PROCESSED";
    public static final String AUDIT_REVIEW_SUBMITTED = "REVIEW_SUBMITTED";

    private AppConstants() {
    }
}