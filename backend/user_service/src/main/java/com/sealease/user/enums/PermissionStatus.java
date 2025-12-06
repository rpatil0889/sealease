package com.sealease.user.enums;

public enum PermissionStatus {
    INACTIVE(0),
    ACTIVE(1),
    DELETED(2);

    /** The code. */
    private final int code;

    /**
     * Instantiates a new Permission status.
     *
     * @param code the code
     */
    PermissionStatus(int code) {
        this.code = code;
    }

    public static boolean isValidStatus(String status) {
        for (PermissionStatus ModuleStatus : PermissionStatus.values()) {
            if (ModuleStatus.name().equalsIgnoreCase(status)) {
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
     * @return the Permission status
     */
    public static PermissionStatus fromCode(int code) {
        for (PermissionStatus status : values()) {
            if (status.getCode() == code) {
                return status;
            }
        }
        throw new IllegalArgumentException("Invalid Permission status code: " + code);
    }
}
