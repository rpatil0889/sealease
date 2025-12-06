package com.sealease.user.enums;

public enum UserStatus {

    INACTIVE(0),
    ACTIVE(1),
    SUSPENDED(2),
    DELETED(3);

    /** The code. */
    private final int code;

    /**
     * Instantiates a new User status.
     *
     * @param code the code
     */
    UserStatus(int code) {
        this.code = code;
    }

    public static boolean isValidStatus(String status) {
        for (UserStatus userStatus : UserStatus.values()) {
            if (userStatus.name().equalsIgnoreCase(status)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Gets the code.
     *
     * @return the code
     */
    public int getCode() {
        return code;
    }

    /**
     * From code.
     *
     * @param code the code
     * @return the User status
     */
    public static UserStatus fromCode(int code) {
        for (UserStatus status : values()) {
            if (status.getCode() == code) {
                return status;
            }
        }
        throw new IllegalArgumentException("Invalid User status code: " + code);
    }
}
