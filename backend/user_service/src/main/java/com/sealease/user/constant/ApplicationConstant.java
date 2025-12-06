package com.sealease.user.constant;

public class ApplicationConstant {

    private ApplicationConstant(){
        // private constructor
    }

    public static final String[] WHITE_LIST = new String[] {
            "/auth/**",
            "/v3/api-docs/**",
            "/swagger-ui/**",
            "/swagger-ui.html",
            "/actuator/**",
            "/ping",
            "/pong"
    };

    public static final String PASSWORD_REGEX="^(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,12}$";
    public static final String USER_SEQUENCE="user_sequence";
    public static final String EXT_USER_PREFIX="EU";
    public static final Integer USER_SEQUENCE_LENGTH=7;

}
