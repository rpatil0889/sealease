package com.sealease.user.enums;

public enum ModuleStatus {

    INACTIVE(0),
    ACTIVE(1),
    DELETED(2);

    /** The code. */
    private final int code;

    /**
     * Instantiates a new Module status.
     *
     * @param code the code
     */
    ModuleStatus(int code) {
        this.code = code;
    }

    public static boolean isValidStatus(String status) {
        for (ModuleStatus ModuleStatus : ModuleStatus.values()) {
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
     * @return the Module status
     */
    public static ModuleStatus fromCode(int code) {
        for (ModuleStatus status : values()) {
            if (status.getCode() == code) {
                return status;
            }
        }
        throw new IllegalArgumentException("Invalid Module status code: " + code);
    }
}
