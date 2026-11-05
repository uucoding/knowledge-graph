package com.uka.knowledge.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 通用文件登记（{@code kg_stored_file}）：文档原件、对话附件、OCR 图片、导出产物共用一张表。
 * 类名不叫 {@code File}，避开 {@code java.io.File}。
 * 业务表不持有 file_id，一律靠 {@code (businessType, businessId)} 反查本表；多态关联没有外键，
 * {@code businessId} 的存在性由应用与白名单保证。{@code OCR_IMAGE} 与 {@code EXPORT} 对应的表尚未建，暂不写入。
 * 判重用 {@link #sha256}，不看文件名；软删只改本行，磁盘或桶里的字节需要独立的清理作业。
 *
 * @author uka
 * @version 1.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("kg_stored_file")
public class StoredFile extends BaseEntity {

    /**
     * 宿主业务类型，{@code business_type VARCHAR(30) NOT NULL}；取值 {@code DOC}/{@code CHAT_ATTACH}/
     * {@code OCR_IMAGE}/{@code EXPORT}，由 {@code ck_stored_file_business_type} 限定。
     */
    @TableField("business_type")
    private String businessType;

    /** 宿主业务主键，{@code business_id BIGINT NOT NULL}，指向 {@link #businessType} 对应表的 {@code id}。 */
    @TableField("business_id")
    private Long businessId;

    /** 上传时的原始文件名，{@code file_name VARCHAR(255) NOT NULL}，下载时回显。 */
    @TableField("file_name")
    private String fileName;

    /** 扩展名，{@code ext VARCHAR(20) NOT NULL}；小写、不含点。 */
    private String ext;

    /** MIME 类型（如 {@code application/pdf}），{@code content_type VARCHAR(100)}，来自上传请求头，可为 null。 */
    @TableField("content_type")
    private String contentType;

    /** 字节数，{@code file_size BIGINT NOT NULL}，{@code ck_stored_file_size CHECK (file_size >= 0)}。 */
    @TableField("file_size")
    private Long fileSize;

    /**
     * 原始字节的 SHA-256，{@code sha256 CHAR(64) NOT NULL}，
     * 格式由 {@code ck_stored_file_sha256 ~ '^[0-9a-f]{64}$'} 限定（小写十六进制）。
     */
    private String sha256;

    /** 存储后端，{@code storage_backend VARCHAR(20) NOT NULL DEFAULT 'LOCAL'}；取值 {@code LOCAL}/{@code S3}/{@code MINIO}，由 {@code ck_stored_file_backend} 限定。 */
    @TableField("storage_backend")
    private String storageBackend;

    /**
     * 对象存储桶名，{@code bucket_name VARCHAR(100)}；{@code LOCAL} 时为 null——
     * {@code ck_stored_file_bucket CHECK (storage_backend = 'LOCAL' OR bucket_name IS NOT NULL)} 要求非 LOCAL 必须有桶。
     */
    @TableField("bucket_name")
    private String bucketName;

    /** 存储内相对键，{@code object_key VARCHAR(500) NOT NULL}；{@code LOCAL} 时是相对 {@code file.upload-path} 的路径。 */
    @TableField("object_key")
    private String objectKey;

    /** 同一宿主下的文件顺序，0 起，{@code sort_no INT NOT NULL DEFAULT 0}。 */
    @TableField("sort_no")
    private Integer sortNo;
}
