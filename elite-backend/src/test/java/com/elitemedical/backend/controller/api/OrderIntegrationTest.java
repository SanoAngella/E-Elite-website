package com.elitemedical.backend.controller.api;

import com.elitemedical.backend.dto.Checkout;
import com.elitemedical.backend.service.OrderService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.annotation.DirtiesContext;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties={"spring.datasource.url=jdbc:h2:mem:orders;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
        "elitemedical.rate-limit.quote-requests.max-requests=100"})
@AutoConfigureMockMvc
@DirtiesContext
@Sql(statements="UPDATE products SET price_rwf=25000, stock=3, availability='IN_STOCK' WHERE id IN (1,2)")
class OrderIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired OrderService orders;
    @Autowired JdbcTemplate db;
    @Autowired ObjectMapper mapper;

    Checkout checkout(long price, int qty) {
        return new Checkout(UUID.randomUUID(), "Test clinic", "test@example.com", "0780000000",
                "Kigali", List.of(new Checkout.Item(1L, 1, price), new Checkout.Item(2L, qty, price)));
    }

    int stock(long id) {
        return db.queryForObject("SELECT stock FROM products WHERE id=?", Integer.class, id);
    }

    @Test
    void checkoutAndAdminWorkflow() throws Exception {
        var request = checkout(25000, 2);
        String body = mapper.writeValueAsString(request);
        var response = mvc.perform(post("/api/orders").contentType("application/json").content(body))
                .andExpect(status().isOk()).andExpect(jsonPath("$.totalRwf").value(75000))
                .andExpect(jsonPath("$.status").value("PENDING")).andReturn();
        String ref = mapper.readTree(response.getResponse().getContentAsString()).get("reference").asText();
        mvc.perform(post("/api/orders").contentType("application/json").content(body))
                .andExpect(status().isOk()).andExpect(jsonPath("$.reference").value(ref));
        assertEquals(3, stock(2));
        mvc.perform(get("/admin/orders")).andExpect(status().is3xxRedirection());
        mvc.perform(get("/admin/orders").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk()).andExpect(content().string(org.hamcrest.Matchers.containsString(ref)));
        mvc.perform(post("/admin/orders/" + ref).with(user("admin").roles("ADMIN"))
                .param("status", "CONFIRMED")).andExpect(status().isForbidden());
        mvc.perform(post("/admin/orders/" + ref).with(user("admin").roles("ADMIN")).with(csrf())
                .param("status", "CONFIRMED")).andExpect(status().is3xxRedirection());
        assertEquals(1, stock(2));
        assertThrows(IllegalArgumentException.class, () -> orders.transition(ref,"CONFIRMED"));
        orders.transition(ref, "CANCELLED");
        assertEquals(3, stock(2));
        assertThrows(IllegalArgumentException.class, () -> orders.transition(ref,"CANCELLED"));
    }

    @Test
    void rollbackAllLinesWhenAnotherOrderTakesTheLastUnit() {
        var first = orders.submit(checkout(25000,3));
        var second = orders.submit(checkout(25000,1));
        orders.transition(first.reference(),"CONFIRMED");
        assertThrows(IllegalArgumentException.class, () -> orders.transition(second.reference(),"CONFIRMED"));
        assertEquals(2, stock(1));
        assertEquals(0, stock(2));
        orders.transition(first.reference(),"FULFILLED");
        assertThrows(IllegalArgumentException.class, () -> orders.transition(first.reference(),"CANCELLED"));
    }

    @Test
    void concurrentConfirmationsCannotSellTheSameStockTwice() throws Exception {
        var first = orders.submit(checkout(25000, 3));
        var second = orders.submit(checkout(25000, 3));
        var pool = Executors.newFixedThreadPool(2);
        var ready = new CountDownLatch(2);
        try {
            var results = List.of(first, second).stream().map(order -> pool.submit(() -> {
                ready.countDown();
                assertTrue(ready.await(10, TimeUnit.SECONDS));
                try {
                    orders.transition(order.reference(), "CONFIRMED");
                    return true;
                } catch (IllegalArgumentException ex) {
                    assertTrue(ex.getMessage().startsWith("Insufficient stock"));
                    return false;
                }
            })).toList();
            assertNotEquals(results.get(0).get(30, TimeUnit.SECONDS), results.get(1).get(30, TimeUnit.SECONDS));
            assertEquals(2, stock(1));
            assertEquals(0, stock(2));
        } finally {
            pool.shutdownNow();
        }
    }

    @Test
    void invalidCartOrChangedPricesAreRejected() throws Exception {
        for (var request : List.of(checkout(1,1),checkout(25000,0),checkout(25000,4))) {
            mvc.perform(post("/api/orders").contentType("application/json").content(mapper.writeValueAsBytes(request)))
                    .andExpect(status().isBadRequest());
        }
        mvc.perform(get("/api/products/1")).andExpect(status().isOk())
            .andExpect(jsonPath("$.priceRwf").value(25000)).andExpect(jsonPath("$.stock").value(3));
        mvc.perform(get("/admin/products/1/edit").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk());
    }
}
