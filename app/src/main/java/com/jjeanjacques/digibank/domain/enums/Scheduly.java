package com.jjeanjacques.digibank.domain.enums;

import java.math.BigDecimal;

public enum Scheduly {
    WEEKLY(7, BigDecimal.valueOf(50)),

    MONTHLY(30, BigDecimal.valueOf(100)),

    SEMIANNUAL(182, BigDecimal.valueOf(150.0));

    public final int days;
    public final BigDecimal valueLimit;


    Scheduly(int days, BigDecimal valueLimit) {
        this.days = days;
        this.valueLimit = valueLimit;
    }
}
