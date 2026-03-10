package com.example.transaction.dto;

import io.micronaut.data.model.Page;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class PaginatedResult<T> {

    private List<T> content;
    private int page;
    private int size;
    private long totalElements;
    private int totalPages;

    public PaginatedResult(Page<T> pageData) {
        this.content = pageData.getContent();
        this.page=pageData.getPageNumber();
        this.size = pageData.getSize();
        this.totalElements = pageData.getTotalSize();
        this.totalPages = pageData.getTotalPages();
    }
}