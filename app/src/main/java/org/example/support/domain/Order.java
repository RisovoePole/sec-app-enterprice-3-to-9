package org.example.support.domain;

import java.math.BigDecimal;

public record Order(Long id, String customerEmail, String product, int quantity, BigDecimal total, String status) {}
