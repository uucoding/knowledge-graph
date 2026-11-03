package com.uka.knowledge.service;

import com.uka.knowledge.entity.StoredFile;

/**
 * 通用文件登记（{@code kg_stored_file}）的 Service 接口。
 * <p>
 * 软删只改库里的行，磁盘/桶里的字节不会自动清理，需要单独的清理作业。
 * </p>
 * <p>
 * 继承 {@code BaseService} 后即拥有单表 CRUD、分页与 {@code removeByIdWithFill}；本期不预置业务方法。
 * 将来加方法时写在本接口与对应实现里，不要往 {@code BaseService} 塞——基类只放跨表通用的东西。
 * </p>
 *
 * @author uka
 * @version 1.0
 */
public interface StoredFileService extends BaseService<StoredFile> {
}
