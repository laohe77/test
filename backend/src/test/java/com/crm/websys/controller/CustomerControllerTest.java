package com.crm.websys.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.crm.websys.dto.CustomerRequest;
import com.crm.websys.dto.PageResult;
import com.crm.websys.entity.Customer;
import com.crm.websys.service.CustomerService;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

@ExtendWith(MockitoExtension.class)
class CustomerControllerTest {

    @Mock
    private CustomerService customerService;

    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();
        mockMvc = MockMvcBuilders.standaloneSetup(new CustomerController(customerService))
                .setValidator(validator)
                .build();
    }

    @Test
    void list_delegatesToService() throws Exception {
        PageResult page = new PageResult(List.of(), 0, 2, 20);
        when(customerService.list(2, 20, "k")).thenReturn(page);

        mockMvc.perform(get("/api/customers").param("page", "2").param("size", "20").param("keyword", "k"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(0))
                .andExpect(jsonPath("$.page").value(2))
                .andExpect(jsonPath("$.size").value(20));

        verify(customerService).list(2, 20, "k");
    }

    @Test
    void get_returnsCustomer() throws Exception {
        Customer c = new Customer();
        c.setId(5L);
        c.setName("王五");
        when(customerService.getById(5L)).thenReturn(c);

        mockMvc.perform(get("/api/customers/5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(5))
                .andExpect(jsonPath("$.name").value("王五"));
    }

    @Test
    void create_acceptsValidBody() throws Exception {
        CustomerRequest req = new CustomerRequest();
        req.setName("赵六");
        Customer saved = new Customer();
        saved.setId(1L);
        saved.setName("赵六");
        when(customerService.create(any(CustomerRequest.class))).thenReturn(saved);

        mockMvc.perform(
                        post("/api/customers")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("赵六"));
    }

    @Test
    void create_rejectsBlankName() throws Exception {
        CustomerRequest req = new CustomerRequest();
        req.setName(" ");

        mockMvc.perform(
                        post("/api/customers")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void update_acceptsValidBody() throws Exception {
        CustomerRequest req = new CustomerRequest();
        req.setName("新名字");
        Customer updated = new Customer();
        updated.setId(3L);
        updated.setName("新名字");
        when(customerService.update(eq(3L), any(CustomerRequest.class))).thenReturn(updated);

        mockMvc.perform(
                        put("/api/customers/3")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("新名字"));
    }

    @Test
    void delete_returnsOk() throws Exception {
        mockMvc.perform(delete("/api/customers/7")).andExpect(status().isOk());

        verify(customerService).delete(7L);
    }
}
