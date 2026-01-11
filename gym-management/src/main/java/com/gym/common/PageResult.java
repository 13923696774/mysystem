package com.gym.common;

import lombok.Data;

import java.util.List;

/**
 * 分页结果类
 */
@Data
public class PageResult<T> {

    /**
     * 总记录数
     */
    private Long total;

    /**
     * 分页数据
     */
    private List<T> rows;

    /**
     * 构造方法
     */
    public PageResult(Long total, List<T> rows) {
        this.total = total;
        this.rows = rows;
    }
}
