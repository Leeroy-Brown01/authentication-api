package com.roomify.authentication_api.service;

import com.roomify.authentication_api.dto.ApiMessageResponse;
import com.roomify.authentication_api.dto.FrontendActivityRequest;
import com.roomify.authentication_api.enums.AuditAction;
import com.roomify.authentication_api.security.SecurityUserPrincipal;
import jakarta.servlet.http.HttpServletRequest;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FrontendActivityService {

    private final AuditService auditService;

    public FrontendActivityService(AuditService auditService) {
        this.auditService = auditService;
    }

    @Transactional
    public ApiMessageResponse ingest(
            FrontendActivityRequest request,
            SecurityUserPrincipal principal,
            HttpServletRequest httpRequest
    ) {
        UUID userId = principal == null ? null : principal.getUserId();
        String details = "activityType=" + request.activityType()
                + ", path=" + request.path()
                + ", details=" + request.details();

        auditService.log(
                AuditAction.FRONTEND_ACTIVITY,
                userId,
                true,
                details,
                httpRequest,
                request.occurredAt()
        );
        return new ApiMessageResponse("Frontend activity recorded");
    }
}
