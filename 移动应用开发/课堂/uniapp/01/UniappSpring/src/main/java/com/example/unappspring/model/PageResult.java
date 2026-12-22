package com.example.unappspring.model;

import java.util.List;

/**
 * 分页结果：表格分页需要「当前页数据 + 总条数 + 总页数」。
 */
public class PageResult<T> {
    private List<T> list;      // 当前页数据
    private long total;        // 总条数
    private int page;          // 当前页码（从 1 开始）
    private int pageSize;      // 每页条数
    private int totalPages;    // 总页数

    public PageResult() {
    }

    public PageResult(List<T> list, long total, int page, int pageSize, int totalPages) {
        this.list = list;
        this.total = total;
        this.page = page;
        this.pageSize = pageSize;
        this.totalPages = totalPages;
    }

    public List<T> getList() { return list; }
    public void setList(List<T> list) { this.list = list; }
    public long getTotal() { return total; }
    public void setTotal(long total) { this.total = total; }
    public int getPage() { return page; }
    public void setPage(int page) { this.page = page; }
    public int getPageSize() { return pageSize; }
    public void setPageSize(int pageSize) { this.pageSize = pageSize; }
    public int getTotalPages() { return totalPages; }
    public void setTotalPages(int totalPages) { this.totalPages = totalPages; }
}
