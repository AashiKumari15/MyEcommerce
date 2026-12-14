package com.ecommerce;

import com.ecommerce.util.DBConnection;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.*;
import org.springframework.mock.web.MockServletContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.support.XmlWebApplicationContext;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class ShopTest {
    static XmlWebApplicationContext context;
    static MockMvc mvc;

    @BeforeAll static void start() {
        assertEquals("jdbc:h2:mem:shop;MODE=MySQL;DB_CLOSE_DELAY=-1", System.getenv("ECOMMERCE_DB_URL"),
                "Use mvn test with the isolated database");
        context = new XmlWebApplicationContext();
        context.setServletContext(new MockServletContext());
        context.setConfigLocation("file:src/main/webapp/WEB-INF/spring-servlet.xml");
        context.refresh();
        mvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    @AfterAll static void stop() {
        if (context != null) context.close();
    }

    @BeforeEach void schema() throws Exception {
        try (var connection = DBConnection.getConnection(); var stmt = connection.createStatement()) {
            assertTrue(connection.getMetaData().getURL().startsWith("jdbc:h2:mem:"));
            stmt.execute("DROP ALL OBJECTS");
            stmt.execute(Files.readString(Path.of("src/main/resources/schema.sql")));
        }
    }

    @Test void customerLifecycle() throws Exception {
        mvc.perform(post("/customer/register").param("name","Ada").param("email","ada@example.org")
                .param("salary","").param("dob","2000-01-03")).andExpect(status().is3xxRedirection());
        mvc.perform(get("/customer/search").param("email","ada")).andExpect(model().attribute("customers", org.hamcrest.Matchers.hasSize(1)));
        mvc.perform(post("/customer/update").param("id","1").param("name","Ada")
                .param("email","new@example.org")).andExpect(status().is3xxRedirection());
        mvc.perform(post("/customer/delete").param("id","1")).andExpect(status().is3xxRedirection());
        mvc.perform(get("/customer/edit").param("id","1")).andExpect(status().isNotFound());
    }

    @Test void duplicateEmail() throws Exception {
        for (int expected : new int[]{302, 409}) {
            mvc.perform(post("/customer/register").param("name","Ada").param("email","ada@example.org"))
                    .andExpect(status().is(expected));
        }
    }

    @Test void invalidCustomer() throws Exception {
        mvc.perform(post("/customer/register").param("name","Ada").param("email","invalid"))
                .andExpect(status().isBadRequest());
    }

    @Test void productLifecycle() throws Exception {
        mvc.perform(post("/product/save").param("name","Book").param("price","12.50").param("stock","0"))
                .andExpect(status().is3xxRedirection());
        mvc.perform(get("/product/edit").param("id","1")).andExpect(status().isOk());
        mvc.perform(post("/product/update").param("id","1").param("name","Book")
                .param("price","14.90").param("stock","10")).andExpect(status().is3xxRedirection());
        mvc.perform(post("/product/delete").param("id","1")).andExpect(status().is3xxRedirection());
    }

    @Test void invalidPrice() throws Exception {
        for (String price : new String[]{"0","-1","1.001","abc","100000000"}) {
            mvc.perform(post("/product/save").param("name","Book").param("price",price).param("stock","1"))
                    .andExpect(status().isBadRequest());
        }
    }

    @Test void invalidStock() throws Exception {
        mvc.perform(post("/product/save").param("name","Book").param("price","1"))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/product/update").param("id","1").param("name","Book")
                .param("price","1").param("stock","-1")).andExpect(status().isBadRequest());
    }

    @Test void missingRows() throws Exception {
        for (String path : new String[]{"/customer/delete","/product/delete"}) {
            mvc.perform(post(path).param("id","42")).andExpect(status().isNotFound());
        }
    }

    @Test void failedWriteDoesNotReportSuccess() throws Exception {
        try (var connection = DBConnection.getConnection(); var stmt = connection.createStatement()) {
            stmt.execute("DROP TABLE customer");
        }
        var result = mvc.perform(post("/customer/register").param("name","Ada").param("email","a@example.org"))
                .andExpect(status().isInternalServerError()).andReturn();
        assertFalse(result.getFlashMap().containsKey("successMessage"));
    }
}
