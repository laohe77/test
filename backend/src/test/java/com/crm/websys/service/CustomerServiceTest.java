package com.crm.websys.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.crm.websys.dto.CustomerRequest;
import com.crm.websys.dto.PageResult;
import com.crm.websys.entity.Customer;
import com.crm.websys.mapper.CustomerMapper;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

    @Mock
    private CustomerMapper customerMapper;

    private CustomerService customerService;

    @BeforeEach
    void setUp() {
        customerService = new CustomerService(customerMapper);
    }

    @Test
    void list_normalizesPageSizeAndKeyword() {
        when(customerMapper.selectPage(0, 10, null)).thenReturn(List.of());
        when(customerMapper.countByKeyword(null)).thenReturn(0L);

        PageResult result = customerService.list(0, -5, "  ");

        assertEquals(1, result.getPage());
        assertEquals(10, result.getSize());
        verify(customerMapper).selectPage(0, 10, null);
        verify(customerMapper).countByKeyword(null);
    }

    @Test
    void list_capsSizeAtMax() {
        when(customerMapper.selectPage(0, 100, null)).thenReturn(List.of());
        when(customerMapper.countByKeyword(null)).thenReturn(0L);

        customerService.list(1, 500, null);

        verify(customerMapper).selectPage(eq(0), eq(100), isNull());
    }

    @Test
    void list_trimsKeyword() {
        when(customerMapper.selectPage(0, 10, "acme")).thenReturn(List.of());
        when(customerMapper.countByKeyword("acme")).thenReturn(0L);

        customerService.list(1, 10, "  acme  ");

        verify(customerMapper).selectPage(0, 10, "acme");
        verify(customerMapper).countByKeyword("acme");
    }

    @Test
    void list_offsetUsesPageAndSize() {
        when(customerMapper.selectPage(20, 10, null)).thenReturn(List.of());
        when(customerMapper.countByKeyword(null)).thenReturn(0L);

        customerService.list(3, 10, null);

        verify(customerMapper).selectPage(20, 10, null);
    }

    @Test
    void getById_throwsWhenMissing() {
        when(customerMapper.selectById(1L)).thenReturn(null);

        ResponseStatusException ex =
                assertThrows(ResponseStatusException.class, () -> customerService.getById(1L));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }

    @Test
    void create_setsDefaultStatusAndReturnsLoaded() {
        CustomerRequest req = new CustomerRequest();
        req.setName("张三");
        when(customerMapper.insert(any(Customer.class))).thenAnswer(
                inv -> {
                    Customer c = inv.getArgument(0);
                    c.setId(10L);
                    return 1;
                });
        Customer loaded = new Customer();
        loaded.setId(10L);
        loaded.setName("张三");
        loaded.setStatus("ACTIVE");
        when(customerMapper.selectById(10L)).thenReturn(loaded);

        Customer out = customerService.create(req);

        ArgumentCaptor<Customer> cap = ArgumentCaptor.forClass(Customer.class);
        verify(customerMapper).insert(cap.capture());
        assertEquals("ACTIVE", cap.getValue().getStatus());
        assertSame(loaded, out);
    }

    @Test
    void update_keepsExistingStatusWhenRequestStatusBlank() {
        Customer existing = new Customer();
        existing.setId(1L);
        existing.setStatus("INACTIVE");
        when(customerMapper.selectById(1L)).thenReturn(existing);
        CustomerRequest req = new CustomerRequest();
        req.setName("李四");
        req.setStatus("   ");
        Customer afterUpdate = new Customer();
        afterUpdate.setId(1L);
        afterUpdate.setName("李四");
        afterUpdate.setStatus("INACTIVE");
        when(customerMapper.selectById(1L)).thenReturn(existing, afterUpdate);

        Customer out = customerService.update(1L, req);

        ArgumentCaptor<Customer> cap = ArgumentCaptor.forClass(Customer.class);
        verify(customerMapper).update(cap.capture());
        assertEquals("INACTIVE", cap.getValue().getStatus());
        assertSame(afterUpdate, out);
    }

    @Test
    void delete_callsMapperAfterVerifyExists() {
        Customer existing = new Customer();
        existing.setId(2L);
        when(customerMapper.selectById(2L)).thenReturn(existing);

        customerService.delete(2L);

        verify(customerMapper).deleteById(2L);
    }

    @Test
    void delete_doesNotDeleteWhenNotFound() {
        when(customerMapper.selectById(99L)).thenReturn(null);

        assertThrows(ResponseStatusException.class, () -> customerService.delete(99L));

        verify(customerMapper, never()).deleteById(any());
    }
}
