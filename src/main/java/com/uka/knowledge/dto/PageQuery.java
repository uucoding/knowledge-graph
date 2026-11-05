package com.uka.knowledge.dto;

import lombok.Data;

/**
 * 分页请求入参：{@code pageNum}/{@code pageSize} 两个字段。
 * 参数名沿用前端发的名字（{@code knowledge-ui/src/api/index.js}），不是 MyBatis-Plus 的
 * {@code current}/{@code size}。业务筛选条件写在各表的 {@code XxxQuery extends PageQuery} 里。
 *
 * @author uka
 * @version 1.0
 */
@Data
public class PageQuery {

    /**
     * 页码，1 基，前端不传时为第 1 页；类型与 {@code new Page<>(current, size)} 一致。
     */
    private long pageNum = 1L;

    /**
     * 每页条数，默认 10；超过 {@code maxLimit=1000} 的部分由分页插件截断。
     */
    private long pageSize = 10L;

    /**
     * 归一化页码：0、负数与缺失一律回到第 1 页。
     *
     * @return 至少为 1 的页码
     */
    public long normalizedPageNum() {
        return pageNum < 1 ? 1L : pageNum;
    }

    /**
     * 归一化每页条数：非法值回到默认 10。
     *
     * @return 至少为 1 的每页条数
     */
    public long normalizedPageSize() {
        return pageSize < 1 ? 10L : pageSize;
    }
}
