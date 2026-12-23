package com.tms.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;
import java.util.Objects;

public class Guard {

    public final static int MAX_NAME_LENGTH=50;
    public final static int MAX_FULL_NAME_LENGTH=101;
    public final static int MAX_EMAIL_LENGTH=100;
    public final static int MAX_TITLE_LENGTH=150;

    private Guard(){}

    public static int requiredPositive(int value, String field){
        if(value<=0){
            throw new IllegalArgumentException(field+" must be a positive integer, got "+ value);
        }
        return value;
    }

    public static String requireText(String value, String field, int maxLength){
        if(value==null || value.isBlank()){
            throw new IllegalArgumentException(field+" must not be blank");
        }
        if(value.length()>maxLength){
            throw new IllegalArgumentException(field+" must not exceed "+maxLength+" characters, got "+value.length());
        }
        String clean=value.strip();
        if(clean.length()>maxLength){
            throw new IllegalArgumentException(field+" must be at most "+maxLength+" characters, got "+clean.length());
        }
        return clean;
    }

    public static BigDecimal requireNonNegative(BigDecimal value, String field){
        Objects.requireNonNull(value,field+" must not be null");
        if(value.signum()<0){
            throw new IllegalArgumentException(field+" must be zero or positive, got "+value.toPlainString());
        }
        return value.setScale(2, RoundingMode.HALF_UP);
    }

    public static String requireEmail(String value, String field){
        String email=requireText(value, field, MAX_EMAIL_LENGTH).strip().toLowerCase(Locale.ROOT);
        int at=email.indexOf('@');
        if(at<=0 || at !=email.lastIndexOf('@') || at==email.length()-1){
            throw new IllegalArgumentException(field+" must have one '@' with text on both sides, got "+email);
        }
        return email;
    }
}
