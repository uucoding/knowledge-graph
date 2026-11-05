package com.uka.knowledge.mapper;

import com.uka.knowledge.entity.StoredFile;

/**
 * 通用文件登记（{@code kg_stored_file}）的 Mapper。
 * <p>
 * 软删只改库里的行，磁盘/桶里的字节不会自动清理，需要单独的清理作业。
 * </p>
 * <p>
 * SQL 全部来自 {@code BaseMapper}，本期不加自定义语句；由 {@code MybatisPlusConfig} 的 {@code @MapperScan} 注册，接口上不标 {@code @Mapper}。
 * </p>
 *
 * @author uka
 * @version 1.0
 */
public interface StoredFileMapper extends BaseMapper<StoredFile> {
}
