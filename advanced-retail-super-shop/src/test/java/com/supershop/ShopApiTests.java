package com.supershop;

import com.jayway.jsonpath.JsonPath;
import com.supershop.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class ShopApiTests {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private ProductRepository products;

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    private long create(String url, String json) throws Exception {
        String body = mvc.perform(post(url).contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(body, "$.id")).longValue();
    }

    private long product(String name, String price, int stock) throws Exception {
        return create("/shop/product", """
                {"name": "%s", "price": %s, "stock": %d}
                """.formatted(name, price, stock));
    }

    private long customer(String name) throws Exception {
        return create("/shop/customer", """
                {"name": "%s", "phone": "01700000000"}
                """.formatted(name));
    }

    private int stock(long productId) {
        return products.findById(productId).orElseThrow().getStock();
    }

    @Test
    void orderTakesUnitsOutOfStockAndPricesTheSale() throws Exception {
        long rice = product("Rice 1kg", "2.50", 10);
        long buyer = customer("Karim");
        mvc.perform(post("/shop/order").param("productId", "" + rice).param("customerId", "" + buyer).param("qty", "3"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.quantity").value(3))
                .andExpect(jsonPath("$.totalPrice").value(7.5));
        assertThat(stock(rice)).isEqualTo(7);
        mvc.perform(get("/shop/orders")).andExpect(status().isOk());
    }

    @Test
    void orderingMoreThanTheStockIsRejected() throws Exception {
        long oil = product("Oil 1L", "3.20", 2);
        long buyer = customer("Rina");
        mvc.perform(post("/shop/order").param("productId", "" + oil).param("customerId", "" + buyer).param("qty", "5"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Not enough stock"));
        assertThat(stock(oil)).isEqualTo(2);
    }

    @Test
    void zeroOrNegativeQuantityIsRejected() throws Exception {
        long salt = product("Salt", "0.40", 5);
        long buyer = customer("Tania");
        // A negative quantity used to add stock back and record a negative total.
        mvc.perform(post("/shop/order").param("productId", "" + salt).param("customerId", "" + buyer).param("qty", "-3"))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/shop/order").param("productId", "" + salt).param("customerId", "" + buyer).param("qty", "0"))
                .andExpect(status().isBadRequest());
        assertThat(stock(salt)).isEqualTo(5);
    }

    @Test
    void unknownProductOrCustomerReturns404() throws Exception {
        long sugar = product("Sugar", "1.10", 5);
        mvc.perform(post("/shop/order").param("productId", "999999").param("customerId", "1").param("qty", "1"))
                .andExpect(status().isNotFound());
        mvc.perform(post("/shop/order").param("productId", "" + sugar).param("customerId", "999999").param("qty", "1"))
                .andExpect(status().isNotFound());
    }

    @Test
    void invalidProductIsRejected() throws Exception {
        mvc.perform(post("/shop/product").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "", "price": -1, "stock": -4}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.price").exists())
                .andExpect(jsonPath("$.errors.stock").exists());
    }

    @Test
    void pricesWithMoreThanTwoDecimalsAreRejected() throws Exception {
        mvc.perform(post("/shop/product").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "Tea", "price": 1.239, "stock": 3}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.price").exists());
    }

    @Test
    void creatingAProductWithAnExistingIdDoesNotOverwriteIt() throws Exception {
        long flour = product("Flour", "1.80", 5);
        long created = create("/shop/product", """
                {"id": %d, "name": "Flour copy", "price": 0.10, "stock": 0}
                """.formatted(flour));
        assertThat(created).isNotEqualTo(flour);
        assertThat(stock(flour)).isEqualTo(5);
        assertThat(products.findById(flour).orElseThrow().getPrice()).isEqualByComparingTo("1.80");
    }
}

