package com.xxx.community.common.utils;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 分页结果工具类
 * 用于封装MyBatis-Plus分页查询的结果
 * @param <T> 数据类型
 */
@Data
public class PageResult<T> implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 总记录数 */
    private Long total;

    /** 总页数 */
    private Long pages;

    /** 当前页码 */
    private Long current;

    /** 每页大小 */
    private Long size;

    /** 数据列表 */
    private List<T> records;

    /**
     * 将MyBatis-Plus的IPage转换为PageResult
     * @param page MyBatis-Plus分页对象
     * @param <T> 数据类型
     * @return 分页结果对象
     */
    public static <T> PageResult<T> of(IPage<T> page) {
        PageResult<T> result = new PageResult<>();
        result.setTotal(page.getTotal());
        result.setPages(page.getPages());
        result.setCurrent(page.getCurrent());
        result.setSize(page.getSize());
        result.setRecords(page.getRecords());
        return result;
    }

    /**
     * 构建MyBatis-Plus的Page对象
     * @param current 当前页码（默认为1）
     * @param size 每页大小（默认为10）
     * @return MyBatis-Plus Page对象
     */
    public static <T> Page<T> buildPage(Long current, Long size) {
        if (current == null || current < 1) {
            current = 1L;
        }
        if (size == null || size < 1) {
            size = 10L;
        }
        return new Page<>(current, size);
    }
}
