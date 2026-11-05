package com.uka.knowledge.service;

import com.uka.knowledge.entity.StoredFile;

/**
 * 通用文件登记（{@code kg_stored_file}）的 Service 接口。
 * <p>
 * 软删只改库里的行，磁盘/桶里的字节不会自动清理，需要单独的清理作业。
 * </p>
 * <p>
 * 单表 CRUD、分页与 {@code removeByIdWithFill} 由 {@code BaseService} 提供，本期不预置业务方法。
 * </p>
 *
 * @author uka
 * @version 1.0
 */
public interface StoredFileService extends BaseService<StoredFile> {
}
