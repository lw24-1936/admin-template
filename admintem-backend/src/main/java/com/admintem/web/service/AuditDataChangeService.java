package com.admintem.web.service;

import com.admintem.web.aspect.AuditTargetType;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * 主数据变更快照记录器。
 *
 * <p>只负责把调用方整理好的敏感字段白名单 Map 序列化为 JSON，再交给审计服务异步落库。
 * 序列化失败只记录告警，不阻断业务；调用方不得把密码、MFA secret 等敏感值放进 Map。</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuditDataChangeService {

    private final AuditLogService auditLogService;
    private final ObjectMapper objectMapper;

    /**
     * 记录一次主数据编辑前后的安全快照。
     *
     * @param action     动作码
     * @param actionName 动作中文名
     * @param targetType 审计目标类型
     * @param targetId   目标主键
     * @param targetName 目标可读名称
     * @param before     变更前安全字段
     * @param after      变更后安全字段
     */
    public void recordUpdate(String action, String actionName, AuditTargetType targetType,
                             String targetId, String targetName,
                             Map<String, Object> before, Map<String, Object> after) {
        try {
            String beforeJson = objectMapper.writeValueAsString(before);
            String afterJson = objectMapper.writeValueAsString(after);
            auditLogService.recordDataChange(action, actionName, targetType, targetId, targetName,
                    beforeJson, afterJson);
        } catch (JsonProcessingException e) {
            log.warn("审计变更快照序列化失败，已跳过: action={}, targetId={}, err={}",
                    action, targetId, e.getOriginalMessage());
        }
    }
}
