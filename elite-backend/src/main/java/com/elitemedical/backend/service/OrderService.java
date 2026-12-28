package com.elitemedical.backend.service;

import com.elitemedical.backend.dto.Checkout;
import com.elitemedical.backend.entity.Availability;
import com.elitemedical.backend.repository.ProductRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class OrderService {
    public record Receipt(String reference, long totalRwf, String status) {}
    public record Line(long productId, String name, int quantity, long unitRwf) {}
    public record Order(String reference, String customerName, String email, String phone,
                        String deliveryAddress, long totalRwf, String status, LocalDateTime createdAt,
                        List<Line> lines) {}

    private final ProductRepository products;
    private final JdbcTemplate db;

    public OrderService(ProductRepository products, JdbcTemplate db) {
        this.products = products;
        this.db = db;
    }

    @Transactional
    public Receipt submit(Checkout request) {
        var existing = db.query("SELECT reference FROM store_orders WHERE request_key=?",
                (rs, i) -> rs.getString(1), request.requestKey().toString());
        if (!existing.isEmpty()) return replay(existing.get(0), request);

        // Browsers send the displayed price for comparison only.
        var lines = new TreeMap<Long, Line>();
        long total = 0;
        for (var item : request.items()) {
            var p = products.findById(item.productId())
                    .orElseThrow(() -> new IllegalArgumentException("A product is no longer available."));
            if (lines.containsKey(p.getId())) throw new IllegalArgumentException("Duplicate product.");
            if (p.getPriceRwf() == null || p.getPriceRwf() != item.expectedPriceRwf())
                throw new IllegalArgumentException("Pricing changed. Review your cart before submitting.");
            if (p.getAvailability() != Availability.IN_STOCK || p.getStock() == null || p.getStock() < item.quantity())
                throw new IllegalArgumentException("Insufficient stock for " + p.getName());
            total = Math.addExact(total, Math.multiplyExact(p.getPriceRwf(), (long) item.quantity()));
            lines.put(p.getId(), new Line(p.getId(), p.getName(), item.quantity(), p.getPriceRwf()));
        }
        var reference = UUID.randomUUID().toString();
        db.update("""
                INSERT INTO store_orders(reference,request_key,customer_name,email,phone,delivery_address,total_rwf,status)
                VALUES (?,?,?,?,?,?,?,'PENDING')
                """, reference, request.requestKey().toString(), request.customerName(), request.email(),
                request.phone(), request.deliveryAddress(), total);
        for (var line : lines.values()) {
            db.update("INSERT INTO order_items(reference,product_id,product_name,quantity,unit_rwf) VALUES (?,?,?,?,?)",
                    reference, line.productId(), line.name(), line.quantity(), line.unitRwf());
        }
        return new Receipt(reference, total, "PENDING");
    }

    private Receipt replay(String reference, Checkout request) {
        var order = read("WHERE reference=?", reference).get(0);
        var items = order.lines().stream()
                .map(l -> new Checkout.Item(l.productId(), l.quantity(), l.unitRwf())).toList();
        if (!order.customerName().equals(request.customerName()) || !order.email().equals(request.email())
                || !order.phone().equals(request.phone()) || !order.deliveryAddress().equals(request.deliveryAddress())
                || !items.equals(request.items().stream().sorted(Comparator.comparing(Checkout.Item::productId)).toList())) {
            throw new IllegalArgumentException("This checkout reference was already used. Review your cart.");
        }
        return new Receipt(reference, order.totalRwf(), order.status());
    }

    public long pendingCount() {
        return db.queryForObject("SELECT count(*) FROM store_orders WHERE status='PENDING'", Long.class);
    }

    @Transactional(readOnly = true)
    public List<Order> page(int page) {
        return read("ORDER BY created_at DESC, reference LIMIT 25 OFFSET ?", 25L * Math.max(page, 0));
    }

    private List<Order> read(String clause, Object argument) {
        var orders = db.query("SELECT * FROM store_orders " + clause, (rs, i) -> new Order(
                rs.getString("reference"), rs.getString("customer_name"), rs.getString("email"),
                rs.getString("phone"), rs.getString("delivery_address"), rs.getLong("total_rwf"),
                rs.getString("status"), rs.getObject("created_at", LocalDateTime.class), new ArrayList<>()), argument);
        for (var order : orders) order.lines().addAll(lines(order.reference()));
        return orders;
    }

    private List<Line> lines(String reference) {
        return db.query("SELECT * FROM order_items WHERE reference=? ORDER BY product_id",
                (rs, i) -> new Line(rs.getLong("product_id"), rs.getString("product_name"),
                        rs.getInt("quantity"), rs.getLong("unit_rwf")), reference);
    }

    @Transactional
    public void transition(String reference, String next) {
        var statuses = db.query("SELECT status FROM store_orders WHERE reference=? FOR UPDATE",
                (rs, i) -> rs.getString(1), reference);
        if (statuses.isEmpty()) throw new IllegalArgumentException("Order not found.");
        String previous = statuses.get(0);
        boolean allowed = switch (previous) {
            case "PENDING" -> next.equals("CONFIRMED") || next.equals("CANCELLED");
            case "CONFIRMED" -> next.equals("FULFILLED") || next.equals("CANCELLED");
            default -> false;
        };
        if (!allowed) throw new IllegalArgumentException("Order status changed. Review it before continuing.");

        // Update in ascending product ID order. Any failed line rolls the whole confirmation back.
        for (var line : lines(reference)) {
            if (next.equals("CONFIRMED")) {
                int count = db.update("""
                        UPDATE products SET stock=stock-?, version=version+1
                        WHERE id=? AND stock>=? AND availability='IN_STOCK'
                        """, line.quantity(), line.productId(), line.quantity());
                if (count != 1) throw new IllegalArgumentException("Insufficient stock for " + line.name());
            } else if (previous.equals("CONFIRMED") && next.equals("CANCELLED")) {
                int count = db.update("UPDATE products SET stock=stock+?, version=version+1 WHERE id=? AND stock IS NOT NULL",
                        line.quantity(), line.productId());
                if (count != 1) throw new IllegalArgumentException("Restore stock tracking for " + line.name() + " first.");
            }
        }
        db.update("UPDATE store_orders SET status=? WHERE reference=?", next, reference);
    }
}
