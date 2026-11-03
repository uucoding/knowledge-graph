package com.uka.knowledge.service.impl;

import com.uka.knowledge.entity.StoredFile;
import com.uka.knowledge.mapper.StoredFileMapper;
import com.uka.knowledge.service.StoredFileService;
import org.springframework.stereotype.Service;

/**
 * 通用文件登记（{@code kg_stored_file}）的 Service 实现。
 * <p>
 * 软删只改库里的行，磁盘/桶里的字节不会自动清理，需要单独的清理作业。
 * </p>
 * <p>
 * 需要依赖注入时用 {@code @RequiredArgsConstructor} + final 字段，不要字段注入；
 * 跨表的“同一事务内完成”约定必须由具体方法自己标 {@code @Transactional}，基类不带事务。
 * </p>
 *
 * @author uka
 * @version 1.0
 */
@Service
public class StoredFileServiceImpl extends BaseServiceImpl<StoredFileMapper, StoredFile> implements StoredFileService {
}
