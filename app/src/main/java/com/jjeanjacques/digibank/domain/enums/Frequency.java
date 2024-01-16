package com.jjeanjacques.digibank.domain.enums;

import java.math.BigDecimal;

public enum Frequency {
    WEEKLY(365, BigDecimal.valueOf(50)),

    MONTHLY(730, BigDecimal.valueOf(100)),

    QUARTERLY(1095, BigDecimal.valueOf(130)),

    SEMIANNUAL(1277, BigDecimal.valueOf(150));

    public final int days;
    public final BigDecimal valueLimit;


    Frequency(int days, BigDecimal valueLimit) {
        this.days = days;
        this.valueLimit = valueLimit;
    }
}
