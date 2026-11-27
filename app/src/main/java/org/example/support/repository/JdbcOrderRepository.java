package org.example.support.repository;

import org.example.support.domain.Order;
import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

@Repository
@Profile("jdbc")
public class JdbcOrderRepository implements OrderRepository {
    private final JdbcTemplate jdbcTemplate;

    public JdbcOrderRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private static final RowMapper<Order> MAPPER = new RowMapper<>() {
        @Override
        public Order mapRow(ResultSet rs, int rowNum) throws SQLException {
            // ResultSet -> Order mapping happens exactly here
            return new Order(
                rs.getLong("id"),
                rs.getString("customer_email"),
                rs.getString("product"),
                rs.getInt("quantity"),
                rs.getBigDecimal("total"),
                rs.getString("status")
            );
        }
    };

    @Override
    public void save(Order order) {
        jdbcTemplate.update(
            "INSERT INTO orders(id, customer_email, product, quantity, total, status) VALUES (?,?,?,?,?,?) " +
            "ON CONFLICT (id) DO UPDATE SET customer_email=EXCLUDED.customer_email, product=EXCLUDED.product, quantity=EXCLUDED.quantity, total=EXCLUDED.total, status=EXCLUDED.status",
            order.id(), order.customerEmail(), order.product(), order.quantity(), order.total(), order.status()
        );
    }

    @Override
    public Optional<Order> findById(Long id) {
        return jdbcTemplate.query("SELECT id, customer_email, product, quantity, total, status FROM orders WHERE id = ?", MAPPER, id)
            .stream().findFirst();
    }
}
