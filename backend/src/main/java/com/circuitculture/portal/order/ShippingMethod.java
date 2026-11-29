package com.circuitculture.portal.order;

import java.math.BigDecimal;

/**
 * Shipping choices offered at checkout.
 * Keep the prices in sync with SHIPPING_METHODS in frontend/src/lib/pricing.js.
 */
public enum ShippingMethod {
    STANDARD("8.95"),
    EXPEDITED("19.95");

    private final BigDecimal cost;

    ShippingMethod(String cost) {
        this.cost = new BigDecimal(cost);
    }

    public BigDecimal getCost() {
        return cost;
    }
}
