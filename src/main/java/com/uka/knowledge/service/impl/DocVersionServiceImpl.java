package com.uka.knowledge.service.impl;

import com.uka.knowledge.entity.DocVersion;
import com.uka.knowledge.mapper.DocVersionMapper;
import com.uka.knowledge.service.DocVersionService;
import org.springframework.stereotype.Service;

/**
 * 文档索引版本（{@code kg_doc_version}）的 Service 实现。
 * <p>
 * 参与召回的条件是 index_status='DONE' 且被 kg_document.current_version_id 指向，两个条件缺一不可。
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
public class DocVersionServiceImpl extends BaseServiceImpl<DocVersionMapper, DocVersion> implements DocVersionService {
}
