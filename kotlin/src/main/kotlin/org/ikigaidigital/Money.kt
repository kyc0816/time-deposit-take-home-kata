package org.ikigaidigital

import java.math.BigDecimal
import java.math.RoundingMode

/** Converts a calculator balance (double) to the two-decimal amount we store and return. */
fun Double.toMoney(): BigDecimal = BigDecimal.valueOf(this).setScale(2, RoundingMode.HALF_UP)
