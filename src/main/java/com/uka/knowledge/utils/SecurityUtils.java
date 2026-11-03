package com.uka.knowledge.utils;

/**
 * 当前操作人（雪花 userId）的线程上下文。
 * <p>
 * 存在的理由：每张表的 {@code create_by}/{@code update_by} 都由应用填充（库内不放触发器），
 * 而 {@code MyMetaObjectHandler} 在一个与 HTTP 请求无关的位置拿不到“是谁”，只能从这里取。
 * </p>
 * <p>
 * 本仓库当前<b>没有鉴权</b>（PRODUCT.md：单人/小团队自托管，租户与账号模型未定），
 * 所以没有上下文时返回 {@link #SYSTEM_USER_ID}。之所以不回退成 {@code null}：
 * MyBatis-Plus 的 {@code strictInsertFill} 遇到 null 值会静默跳过该字段，
 * 于是落库时报 {@code create_by} 的 NOT NULL 违反，堆栈指向的是 DAO 而不是漏填身份的那一层，
 * 排查成本极高。0 是运维/回填脚本约定的 SYSTEM 取值，显式、可查询、可事后区分。
 * </p>
 * <p>
 * 两个要注意的边界：
 * <ul>
 *   <li>值是 {@link ThreadLocal}，不会自动跨线程传递。索引/摘要这类异步任务里若直接调用本类，
 *       拿到的是 SYSTEM=0；而 schema 对 {@code kg_doc_version.create_by} 的语义是
 *       “触发本次索引的人”，所以提交任务时必须把发起人 id 随任务参数带过去，再在工作线程内 {@link #setUserId(Long)}。</li>
 *   <li>线程会被池复用，用完必须 {@link #clear()}，否则下一个请求会读到上一个用户的身份。</li>
 * </ul>
 * </p>
 *
 * @author uka
 * @version 1.0
 */
public final class SecurityUtils {

    /**
     * 无用户上下文时的兜底身份：运维/回填脚本必须显式传 {@code create_by/update_by}，
     * 约定 0 = SYSTEM 并在脚本注释里声明。
     */
    public static final long SYSTEM_USER_ID = 0L;

    /**
     * 每个请求线程一份，key 不存在表示“没设过身份”（与显式设成 0 等价处理，都归 SYSTEM）。
     */
    private static final ThreadLocal<Long> USER_ID = new ThreadLocal<>();

    private SecurityUtils() {
        throw new UnsupportedOperationException("工具类不允许实例化");
    }

    /**
     * 设置当前线程的操作人；传 null 等同于清除，之后取到 SYSTEM。
     *
     * @param userId 雪花 userId
     */
    public static void setUserId(Long userId) {
        if (userId == null) {
            USER_ID.remove();
        } else {
            USER_ID.set(userId);
        }
    }

    /**
     * 取当前操作人，永远非 null：没设过身份时返回 {@link #SYSTEM_USER_ID}。
     *
     * @return 雪花 userId 或 SYSTEM=0
     */
    public static Long getUserId() {
        Long userId = USER_ID.get();
        return userId == null ? SYSTEM_USER_ID : userId;
    }

    /**
     * 是否处于“没有真实用户”的状态。审计类接口或告警可以用它把 SYSTEM 写入单独标出来。
     *
     * @return true 表示当前会写成 SYSTEM=0
     */
    public static boolean isSystem() {
        return SYSTEM_USER_ID == getUserId();
    }

    /**
     * 清除本线程身份。拦截器/过滤器必须在 finally 里调用——线程池会复用线程，
     * 不清理等于把上一个用户的身份借给下一个请求。
     */
    public static void clear() {
        USER_ID.remove();
    }
}
