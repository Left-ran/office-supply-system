package com.office.util;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 分页工具类
 * 负责：页码/每页条数规范化、计算总页数、计算 SQL limit 起始下标、承载当前页数据
 *
 * @param <T> 当前页的数据类型
 */
public class PageUtil<T> implements Serializable {

    /**
     * 默认每页条数
     */
    public static final int DEFAULT_PAGE_SIZE = 10;

    /**
     * 当前页码，从 1 开始
     */
    private int pageNum = 1;

    /**
     * 每页条数
     */
    private int pageSize = DEFAULT_PAGE_SIZE;

    /**
     * 总记录数
     */
    private int totalCount = 0;

    /**
     * 查询条件回显（如关键字、状态等），便于分页链接保留条件
     */
    private String keyword = "";

    /**
     * 当前页数据
     */
    private List<T> list = Collections.emptyList();

    public PageUtil() {
    }

    public PageUtil(Integer pageNum, Integer pageSize) {
        this.pageNum = normalizePageNum(pageNum);
        this.pageSize = normalizePageSize(pageSize);
    }

    /**
     * 规范化页码：为空或小于 1 时返回 1
     */
    public static int normalizePageNum(Integer pageNum) {
        if (pageNum == null || pageNum < 1) {
            return 1;
        }
        return pageNum;
    }

    /**
     * 规范化每页条数：为空或不在 1~100 之间时使用默认值
     */
    public static int normalizePageSize(Integer pageSize) {
        if (pageSize == null || pageSize < 1 || pageSize > 100) {
            return DEFAULT_PAGE_SIZE;
        }
        return pageSize;
    }

    /**
     * 当前页查询起始下标（用于 MySQL limit ?,?）
     */
    public int getStartIndex() {
        return (pageNum - 1) * pageSize;
    }

    /**
     * 总页数（至少 1 页，便于页面展示）
     */
    public int getTotalPage() {
        if (totalCount <= 0) {
            return 1;
        }
        return (totalCount + pageSize - 1) / pageSize;
    }

    /**
     * 是否还有下一页
     */
    public boolean isHasNext() {
        return pageNum < getTotalPage();
    }

    /**
     * 是否还有上一页
     */
    public boolean isHasPrev() {
        return pageNum > 1;
    }

    /**
     * 根据总数修正当前页码（避免删除后页码越界），并返回自身
     */
    public PageUtil<T> fixPageNum() {
        int totalPage = getTotalPage();
        if (pageNum > totalPage) {
            pageNum = totalPage;
        }
        if (pageNum < 1) {
            pageNum = 1;
        }
        return this;
    }

    /**
     * 生成页码列表（用于页面上的数字分页条，最多显示 5 个页码）
     */
    public List<Integer> getPageNumbers() {
        List<Integer> numbers = new ArrayList<>();
        int totalPage = getTotalPage();
        int start = Math.max(1, pageNum - 2);
        int end = Math.min(totalPage, start + 4);
        start = Math.max(1, end - 4);
        for (int i = start; i <= end; i++) {
            numbers.add(i);
        }
        return numbers;
    }

    // ---------------- getter / setter ----------------

    public int getPageNum() {
        return pageNum;
    }

    public void setPageNum(int pageNum) {
        this.pageNum = normalizePageNum(pageNum);
    }

    public int getPageSize() {
        return pageSize;
    }

    public void setPageSize(int pageSize) {
        this.pageSize = normalizePageSize(pageSize);
    }

    public int getTotalCount() {
        return totalCount;
    }

    public void setTotalCount(int totalCount) {
        this.totalCount = totalCount < 0 ? 0 : totalCount;
    }

    public String getKeyword() {
        return keyword;
    }

    public void setKeyword(String keyword) {
        this.keyword = keyword == null ? "" : keyword;
    }

    public List<T> getList() {
        return list;
    }

    public void setList(List<T> list) {
        this.list = list == null ? Collections.emptyList() : list;
    }
}
