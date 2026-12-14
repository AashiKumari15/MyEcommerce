package com.ecommerce.service;

import com.ecommerce.model.Customer;
import com.ecommerce.model.Product;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.net.URI;

final class InputChecks {
    private InputChecks() {}

    private static String text(String value) {
        return value == null ? "" : value.strip();
    }

    private static void require(boolean valid, String message) {
        if (!valid) throw new InvalidInput(message);
    }

    static void validate(Customer c) {
        c.setName(text(c.getName()));
        c.setEmail(text(c.getEmail()));
        c.setPhone(text(c.getPhone()));
        require(c.getName().length() >= 2 && c.getName().length() <= 100,
                "Enter a customer name of 2 to 100 characters.");
        require(c.getEmail().length() <= 100 && c.getEmail().matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+"),
                "Enter a valid email address of up to 100 characters.");
        require(c.getPhone().isEmpty() || c.getPhone().matches("[0-9]{10}"),
                "Enter a 10-digit phone number or leave it blank.");
        require(c.getSalary() == null || (c.getSalary() >= 0 && c.getSalary() <= 999999999),
                "Salary must be between 0 and 999999999.");
        require(c.getDob() == null || !c.getDob().isAfter(LocalDate.now()),
                "Date of birth cannot be in the future.");
        c.setCity(text(c.getCity()));
        c.setAddress(text(c.getAddress()));
        require(c.getCity().length() <= 50 && c.getAddress().length() <= 255,
                "Use up to 50 characters for city and 255 for address.");
    }

    static void validate(Product p) {
        p.setName(text(p.getName()));
        require(p.getName().length() >= 2 && p.getName().length() <= 150,
                "Enter a product name of 2 to 150 characters.");
        BigDecimal price = p.getPrice();
        require(price != null && price.compareTo(new BigDecimal("0.01")) >= 0
                && price.compareTo(new BigDecimal("99999999.99")) <= 0 && price.scale() <= 2,
                "Enter a price from 0.01 to 99999999.99 with at most two decimal places.");
        require(p.getStock() != null && p.getStock() >= 0, "Enter a non-negative stock quantity.");
        p.setCategory(text(p.getCategory()));
        p.setDescription(text(p.getDescription()));
        p.setImageUrl(text(p.getImageUrl()));
        require(p.getCategory().length() <= 100 && p.getDescription().length() <= 500,
                "Use up to 100 characters for category and 500 for description.");
        if (!p.getImageUrl().isEmpty()) {
            require(p.getImageUrl().length() <= 500 && validUrl(p.getImageUrl()),
                    "Enter an HTTP or HTTPS image URL of up to 500 characters.");
        }
    }

    private static boolean validUrl(String value) {
        try {
            URI uri = URI.create(value);
            return uri.getHost() != null && ("https".equalsIgnoreCase(uri.getScheme())
                    || "http".equalsIgnoreCase(uri.getScheme()));
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}
