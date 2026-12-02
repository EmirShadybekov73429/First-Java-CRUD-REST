package pl.vistula.customers;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class CustomerApiTest {

    @Autowired
    MockMvc mvc;

    @Test
    void getAllReturnsSampleData() throws Exception {
        mvc.perform(get("/api/customers")).andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(4)));
    }

    @Test
    void filterByName() throws Exception {
        mvc.perform(get("/api/customers").param("name", "john")).andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    void createUpdateDelete() throws Exception {
        String created = mvc.perform(post("/api/customers").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"firstName\":\"Ola\",\"lastName\":\"Nowak\",\"email\":\"ola@example.com\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andReturn().getResponse().getContentAsString();
        Integer id = JsonPath.read(created, "$.id");

        mvc.perform(put("/api/customers/" + id).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"firstName\":\"Ola\",\"lastName\":\"Wisniewska\",\"email\":\"ola@example.com\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lastName").value("Wisniewska"));

        mvc.perform(delete("/api/customers/" + id)).andExpect(status().isNoContent());
        mvc.perform(get("/api/customers/" + id)).andExpect(status().isNotFound());
    }

    @Test
    void invalidBodyReturns400() throws Exception {
        mvc.perform(post("/api/customers").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"firstName\":\"\",\"lastName\":\"X\",\"email\":\"not-an-email\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details.email").exists());
    }

    @Test
    void missingCustomerReturns404() throws Exception {
        mvc.perform(get("/api/customers/999")).andExpect(status().isNotFound());
        mvc.perform(delete("/api/customers/999")).andExpect(status().isNotFound());
    }

    @Test
    void infoEndpoint() throws Exception {
        mvc.perform(get("/api/info")).andExpect(status().isOk())
                .andExpect(jsonPath("$.studentId").value("73429"))
                .andExpect(jsonPath("$.applicationName").value("Customer-Manager-API"))
                .andExpect(jsonPath("$.version").value("1.0.0"));
    }
}
