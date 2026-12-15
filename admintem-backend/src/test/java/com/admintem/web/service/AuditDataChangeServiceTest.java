package com.admintem.web.service;

import com.admintem.web.aspect.AuditTargetType;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentCaptor.forClass;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

/**
 * 审计变更快照记录器单元测试。
 */
class AuditDataChangeServiceTest {

    @Test
    @DisplayName("快照：Map 序列化为 JSON 后交给审计服务")
    void recordUpdateSerializesSafeSnapshot() {
        AuditLogService auditLogService = mock(AuditLogService.class);
        AuditDataChangeService service = new AuditDataChangeService(auditLogService, new ObjectMapper());
        Map<String, Object> before = new LinkedHashMap<>();
        before.put("nickName", "旧昵称");
        Map<String, Object> after = new LinkedHashMap<>();
        after.put("nickName", "新昵称");
        after.put("passwordChanged", true);

        service.recordUpdate("USER_UPDATE", "更新用户", AuditTargetType.USER,
                "2", "test", before, after);

        var beforeCaptor = forClass(String.class);
        var afterCaptor = forClass(String.class);
        verify(auditLogService).recordDataChange(
                eq("USER_UPDATE"), eq("更新用户"), eq(AuditTargetType.USER),
                eq("2"), eq("test"), beforeCaptor.capture(), afterCaptor.capture());
        assertThat(beforeCaptor.getValue()).contains("旧昵称");
        assertThat(afterCaptor.getValue()).contains("新昵称", "passwordChanged");
        assertThat(afterCaptor.getValue()).doesNotContain("passwordHash", "mfaSecret");
    }
}
