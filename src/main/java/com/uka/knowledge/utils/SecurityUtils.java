package com.uka.knowledge.utils;

/**
 * 当前操作人（雪花 userId）的线程上下文。
 * <p>
 * 各表的 {@code create_by}/{@code update_by} 由 {@code MyMetaObjectHandler} 从这里取值填充；
 * 没有上下文时 {@link #getUserId()} 返回 {@link #SYSTEM_USER_ID}，永不返回 null。
 * 值是 {@link ThreadLocal}：不跨线程传递，异步任务需自行把发起人 id 带过去再 {@link #setUserId(Long)}；
 * 线程池会复用线程，用完必须 {@link #clear()}。
 * </p>
 *
 * @author uka
 * @version 1.0
 */
public final class SecurityUtils {

    /**
     * 无用户上下文时的兜底身份，约定 0 = SYSTEM。
     */
    public static final long SYSTEM_USER_ID = 0L;

    /**
     * 每个请求线程一份；没设过身份时按 SYSTEM 处理。
     */
    private static final ThreadLocal<Long> USER_ID = new ThreadLocal<>();

    private SecurityUtils() {
        throw new UnsupportedOperationException("工具类不允许实例化");
    }

    /**
     * 设置当前线程的操作人；传 null 等同于清除。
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
     * 取当前操作人。
     *
     * @return 雪花 userId，没设过身份时为 {@link #SYSTEM_USER_ID}
     */
    public static Long getUserId() {
        Long userId = USER_ID.get();
        return userId == null ? SYSTEM_USER_ID : userId;
    }

    /**
     * 当前线程是否处于“没有真实用户”的状态。
     *
     * @return true 表示本次写入的身份会是 SYSTEM=0
     */
    public static boolean isSystem() {
        return SYSTEM_USER_ID == getUserId();
    }

    /**
     * 清除本线程身份。
     */
    public static void clear() {
        USER_ID.remove();
    }
}
