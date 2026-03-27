package com.crm.websys.mapper;

import com.crm.websys.entity.Customer;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface CustomerMapper {

    List<Customer> selectPage(
            @Param("offset") int offset,
            @Param("limit") int limit,
            @Param("keyword") String keyword);

    long countByKeyword(@Param("keyword") String keyword);

    Customer selectById(@Param("id") Long id);

    int insert(Customer customer);

    int update(Customer customer);

    int deleteById(@Param("id") Long id);
}
