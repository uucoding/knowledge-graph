package com.uka.knowledge.mapper;

import com.uka.knowledge.entity.StoredFile;

/**
 * 通用文件登记（{@code kg_stored_file}）的 Mapper。
 * <p>
 * 软删只改库里的行，磁盘/桶里的字节不会自动清理，需要单独的清理作业。
 * </p>
 * <p>
 * 本期不加自定义 SQL：单表读写、分页与带审计的逻辑删除都由 {@code BaseMapper} 提供。
 * 注册方式是 {@code MybatisPlusConfig} 上的 {@code @MapperScan}，不要再给接口标 {@code @Mapper}。
 * </p>
 *
 * @author uka
 * @version 1.0
 */
public interface StoredFileMapper extends BaseMapper<StoredFile> {
}
