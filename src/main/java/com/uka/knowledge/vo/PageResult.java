package com.uka.knowledge.vo;

import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.Data;

import java.util.List;

/**
 * 分页结果视图：只把前端要的四件事吐出去（{@code records/total/pageNum/pageSize}）。
 * <p>
 * 为什么不直接把 MyBatis-Plus 的 {@code Page<T>} 当响应体：{@code Page} 还带着
 * {@code pages/current/size/orders/optimizeCountSql/searchCount} 这些内部字段，
 * 序列化后既噪声大又把分页实现细节暴露给前端，将来换分页实现就是破坏性改动。
 * </p>
 * <p>
 * 字段命名对齐旧前端：它读 {@code data.records} 与 {@code data.total}
 * （见 {@code knowledge-ui/src/views/} 里 OcrView/NodeView/RelationView 的分页表格），
 * 同时它请求分页时发的参数名是 {@code pageNum}/{@code pageSize}，与 {@code com.uka.knowledge.dto.PageQuery} 一致。
 * </p>
 * <p>
 * 注意：{@code total} 是 {@code count(*)} 的结果，软删过滤由 MyBatis-Plus 的 {@code @TableLogic} 自动加，
 * 不需要在这里再减。
 * </p>
 *
 * @param <T> 行数据类型
 * @author uka
 * @version 1.0
 */
@Data
public class PageResult<T> {

    /**
     * 当前页数据，按查询的排序条件返回；永不为 null（空页给空列表，省得前端判空）。
     */
    private List<T> records;

    /**
     * 满足条件的总行数（用于算页码）。
     */
    private long total;

    /**
     * 当前页码，1 基，回显给前端以保持与请求参数同名。
     */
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
