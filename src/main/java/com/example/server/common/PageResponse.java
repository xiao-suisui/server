package com.example.server.common;

import org.springframework.data.domain.Page;

import java.util.List;

public class PageResponse<T> {

    private List<T> records;
    private long total;
    private int page;
    private int size;

    public static <T> PageResponse<T> from(Page<T> pageData) {
        PageResponse<T> response = new PageResponse<>();
        response.setRecords(pageData.getContent());
        response.setTotal(pageData.getTotalElements());
        response.setPage(pageData.getNumber() + 1);
        response.setSize(pageData.getSize());
        return response;
    }

    public List<T> getRecords() {
        return records;
    }

    public void setRecords(List<T> records) {
        this.records = records;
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

