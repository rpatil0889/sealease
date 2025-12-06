package com.sealease.user.enums;

public enum RoleStatus {

    INACTIVE(0),
    ACTIVE(1),
    SUSPENDED(2),
    DELETED(3);

    /** The code. */
    private final int code;

    /**
     * Instantiates a new Role status.
     *
     * @param code the code
     */
    RoleStatus(int code) {
        this.code = code;
    }

    public static boolean isValidStatus(String status) {
        for (RoleStatus roleStatus : RoleStatus.values()) {
            if (roleStatus.name().equalsIgnoreCase(status)) {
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
     * @return the Role status
     */
    public static RoleStatus fromCode(int code) {
        for (RoleStatus status : values()) {
            if (status.getCode() == code) {
                return status;
            }
        }
        throw new IllegalArgumentException("Invalid Role status code: " + code);
    }
}
