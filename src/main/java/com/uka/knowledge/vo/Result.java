package com.uka.knowledge.vo;

import lombok.Data;

/**
 * 统一响应包装体：{@code {code, message, data}}。
 * <p>
 * 这个形状不是风格选择，而是前端的硬约定：{@code knowledge-ui/src/api/request.js} 会拦一道响应，
 * <b>只有 code == 200 算成功</b>，其余一律判失败，并且对非 GET 请求直接把 {@code message} 用
 * {@code ElMessage} 弹给用户。所以：
 * <ul>
 *   <li>{@code message} 是给人看的中文句子，不是异常堆栈、不是英文枚举名；</li>
 *   <li>失败时 {@code data} 留 null，不要塞半成品对象——前端在失败分支不会读它；</li>
 *   <li>不要把业务失败（如“知识库重名”）做成 HTTP 4xx + 裸文本，那样 message 弹不出来。</li>
 * </ul>
 * 新控制器一律返回本类型（AGENTS.md 后端约定第 1 条）。已有的 {@code GET /api/health} 是骨架探活接口，
 * 返回裸 Map，属于历史遗留，不代表新接口的写法。
 * </p>
 *
 * @param <T> 业务数据类型
 * @author uka
 * @version 1.0
 */
@Data
public class Result<T> {

    /**
     * 成功码。前端以此判断成功，取值不可改。
     */
    public static final int CODE_SUCCESS = 200;

    /**
     * 未细分的服务端失败码。需要让前端区分场景时再往上加具体码，不要随手造。
     */
    public static final int CODE_ERROR = 500;

    /**
     * 状态码：200 成功，其余失败。
     */
    private int code;

    /**
     * 面向用户的中文提示；失败时它会被前端弹出。
     */
    private String message;

    /**
     * 业务数据，失败时为 null。
     */
    private T data;

    private Result(int code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }

    /**
     * 成功且无返回数据（新增/修改/删除类接口用）。
     *
     * @return code=200 的响应
     */
    public static <T> Result<T> ok() {
        return new Result<>(CODE_SUCCESS, "操作成功", null);
    }

    /**
     * 成功并带回数据。
     *
     * @param data 业务数据，可为 null
     * @return code=200 的响应
     */
    public static <T> Result<T> ok(T data) {
        return new Result<>(CODE_SUCCESS, "操作成功", data);
    }

    /**
     * 失败，带自定义码（例如 40901 表示知识库重名之类需要前端区分的情况）。
     *
     * @param code 非 200 的状态码
     * @param message 中文提示，会被前端弹出
     * @return 失败响应
     */
    public static <T> Result<T> fail(int code, String message) {
        return new Result<>(code, message, null);
    }

    /**
     * 失败，用默认的 {@link #CODE_ERROR}。
     *
     * @param message 中文提示
     * @return 失败响应
     */
    public static <T> Result<T> fail(String message) {
        return new Result<>(CODE_ERROR, message, null);
    }
}
