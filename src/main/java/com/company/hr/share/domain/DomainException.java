package com.company.hr.share.domain;

//public class DomainException extends RuntimeException {
//    public DomainException(String message) {
//        super(message);
//    }
//}


public class DomainException extends RuntimeException {

    private static final String DEFAULT_CODE = "DOMAIN_RULE_VIOLATION";

    private final String code;

    public DomainException(String message) {
        this(DEFAULT_CODE, message);
    }

    public DomainException(String code, String message) {
        super(message);
        this.code = code;
    }

    public String code() {
        return code;
    }
}