package com.crm.websys.service;

import com.crm.websys.dto.CustomerRequest;
import com.crm.websys.dto.PageResult;
import com.crm.websys.entity.Customer;
import com.crm.websys.mapper.CustomerMapper;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class CustomerService {

    private static final int DEFAULT_SIZE = 10;
    private static final int MAX_SIZE = 100;

    private final CustomerMapper customerMapper;

    public CustomerService(CustomerMapper customerMapper) {
        this.customerMapper = customerMapper;
    }

    public PageResult list(int page, int size, String keyword) {
        if (page < 1) {
            page = 1;
        }
        if (size < 1) {
            size = DEFAULT_SIZE;
        }
        if (size > MAX_SIZE) {
            size = MAX_SIZE;
        }
        int offset = (page - 1) * size;
        String kw = keyword != null ? keyword.trim() : "";
        if (kw.isEmpty()) {
            keyword = null;
        } else {
            keyword = kw;
        }
        List<Customer> items = customerMapper.selectPage(offset, size, keyword);
        long total = customerMapper.countByKeyword(keyword);
        return new PageResult(items, total, page, size);
    }

    public Customer getById(Long id) {
        Customer c = customerMapper.selectById(id);
        if (c == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "客户不存在");
        }
        return c;
    }

    @Transactional
    public Customer create(CustomerRequest request) {
        Customer c = toEntity(request, null);
        if (c.getStatus() == null || c.getStatus().isBlank()) {
            c.setStatus("ACTIVE");
        }
        customerMapper.insert(c);
        return customerMapper.selectById(c.getId());
    }

    @Transactional
    public Customer update(Long id, CustomerRequest request) {
        Customer existing = getById(id);
        Customer c = toEntity(request, id);
        if (c.getStatus() == null || c.getStatus().isBlank()) {
            c.setStatus(existing.getStatus());
        }
        customerMapper.update(c);
        return customerMapper.selectById(id);
    }

    @Transactional
    public void delete(Long id) {
        getById(id);
        customerMapper.deleteById(id);
    }

    private static Customer toEntity(CustomerRequest r, Long id) {
        Customer c = new Customer();
        c.setId(id);
        c.setName(r.getName());
        c.setPhone(r.getPhone());
        c.setEmail(r.getEmail());
        c.setCompany(r.getCompany());
        c.setStatus(r.getStatus());
        c.setRemark(r.getRemark());
        return c;
    }
}
