package com.crm.websys.dto;

import com.crm.websys.entity.Customer;
import java.util.List;

public class PageResult {

    private List<Customer> items;
    private long total;
    private int page;
    private int size;

    public PageResult() {}

    public PageResult(List<Customer> items, long total, int page, int size) {
        this.items = items;
        this.total = total;
        this.page = page;
        this.size = size;
    }

    public List<Customer> getItems() {
        return items;
    }

    public void setItems(List<Customer> items) {
        this.items = items;
    }

    public long getTotal() {
        return total;
    }

    public void setTotal(long total) {
        this.total = total;
    }

    public int getPage() {
        return page;
    }

    public void setPage(int page) {
        this.page = page;
    }

    public int getSize() {
        return size;
    }

    public void setSize(int size) {
        this.size = size;
    }
}
