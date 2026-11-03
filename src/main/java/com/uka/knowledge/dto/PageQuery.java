package com.uka.knowledge.dto;

import lombok.Data;

/**
 * 分页请求入参：只有 {@code pageNum}/{@code pageSize} 两个字段。
 * <p>
 * 参数名沿用旧前端的写法（它发的是 {@code pageNum}/{@code pageSize}，见
 * {@code knowledge-ui/src/api/index.js} 里 {@code /node/list}、{@code /document/list} 等），
 * 不是 MyBatis-Plus 的 {@code current}/{@code size}——名字对不上时前端传参会静默失效，
 * 于是永远拿默认值的第一页，属于“忘了也不报错”的那类坑。
 * </p>
 * <p>
 * 具体业务列表的筛选条件不要再加进这个类，而是各自出一个 {@code XxxQuery extends PageQuery}，
 * 保持“分页是横切关注点、筛选是业务”的边界。
 * </p>
 *
 * @author uka
 * @version 1.0
 */
@Data
public class PageQuery {

    /**
     * 页码，1 基。前端不传时落在第 1 页。
     * 用 long 是为了直接喂给 {@code new Page<>(current, size)}，省一次转换。
     */
    private long pageNum = 1L;

    /**
     * 每页条数，默认 10。
     * 上限不由这里管：{@code MybatisPlusConfig} 给分页插件设了 {@code maxLimit=1000}，
     * 传更大的值会被插件截断，避免一次列表请求拖出整表扫描加全量向量。
     */
    private long pageSize = 10L;

    /**
     * 归一化页码：非法值（0、负数、前端漏传）一律回到第 1 页。
     * MyBatis-Plus 会把页码当偏移量算，负页码会算出负偏移。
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
