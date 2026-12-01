package com.example.day1.common;

import java.util.Collections;
import java.util.List;

/**
 * 通用分页结果对象。
 *
 * <p>遵循阿里开发手册：接口返回使用明确的 DTO，避免直接使用 Map 造成字段含义不清。</p>
 *
 * @param <T> 列表元素类型
 */
public class PageResult<T> {

    /** 当前页数据 */
    private final List<T> list;

    /** 总记录数 */
    private final long total;

    /** 当前页码（从 1 开始） */
    private final int page;

    /** 每页大小 */
    private final int size;

    public PageResult(List<T> list, long total, int page, int size) {
        this.list = list == null ? Collections.emptyList() : list;
        this.total = total;
        this.page = page;
        this.size = size;
    }

    public List<T> getList() {
        return list;
    }

    public long getTotal() {
        return total;
    }

    public int getPage() {
        return page;
    }

    public int getSize() {
        return size;
    }
}
