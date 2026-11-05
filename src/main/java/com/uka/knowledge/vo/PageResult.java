package com.uka.knowledge.vo;

import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.Data;

import java.util.List;

/**
 * 分页结果视图，只输出 {@code records/total/pageNum/pageSize} 四个字段，
 * 不带 MyBatis-Plus {@code Page} 的内部字段。
 * 字段名与请求参数同 {@code com.uka.knowledge.dto.PageQuery} 对齐；
 * {@code total} 是 {@code count(*)} 的结果，软删过滤由 {@code @TableLogic} 负责。
 *
 * @param <T> 行数据类型
 * @author uka
 * @version 1.0
 */
@Data
public class PageResult<T> {

    /** 当前页数据，永不为 null（空页为空列表）。 */
    private List<T> records;

    /** 满足条件的总行数。 */
    private long total;

    /** 当前页码，1 基。 */
    private long pageNum;

    /**
     * 每页条数。
     */
    private long pageSize;

    /**
     * 由 MyBatis-Plus 的分页对象转换。
     *
     * @param page 分页查询结果，可为 null（视为空页）
     * @return 视图对象
     */
    public static <T> PageResult<T> of(IPage<T> page) {
        PageResult<T> result = new PageResult<>();
        if (page == null) {
            result.setRecords(List.of());
            result.setTotal(0L);
            result.setPageNum(1L);
            result.setPageSize(0L);
            return result;
        }
        result.setRecords(page.getRecords() == null ? List.of() : page.getRecords());
        result.setTotal(page.getTotal());
        result.setPageNum(page.getCurrent());
        result.setPageSize(page.getSize());
        return result;
    }
}
