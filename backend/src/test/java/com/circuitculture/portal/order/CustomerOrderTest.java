package com.circuitculture.portal.order;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CustomerOrderTest {

    @Test
    void addsTaxOnItemsAndShippingToTheTotal() {
        CustomerOrder order = orderWith(ShippingMethod.STANDARD);

        assertEquals(new BigDecimal("206.00"), order.getSubtotal());
        assertEquals(new BigDecimal("8.95"), order.getShippingCost());
        assertEquals(new BigDecimal("14.42"), order.getTax());
        assertEquals(new BigDecimal("229.37"), order.getTotal());
    }

    @Test
    void chargesMoreForExpeditedShipping() {
        CustomerOrder order = orderWith(ShippingMethod.EXPEDITED);

        assertEquals(new BigDecimal("19.95"), order.getShippingCost());
        assertEquals(new BigDecimal("240.37"), order.getTotal());
    }

    /** An order with $206.00 of items, the example used in D2. */
    private CustomerOrder orderWith(ShippingMethod method) {
        CustomerOrder order = new CustomerOrder("CC-100000", "Test Shopper", "test@example.com",
                "1 Main St", method);
        order.addItem(new OrderItem(1L, "Hoodie", "M", "Black", 2, new BigDecimal("68.00")));
        order.addItem(new OrderItem(2L, "Tee", "M", "White", 1, new BigDecimal("70.00")));
        return order;
    }
}
