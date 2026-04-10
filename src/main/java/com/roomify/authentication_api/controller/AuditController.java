package com.roomify.authentication_api.controller;

import com.roomify.authentication_api.constant.ApiPaths;
import com.roomify.authentication_api.dto.ApiMessageResponse;
import com.roomify.authentication_api.dto.FrontendActivityRequest;
import com.roomify.authentication_api.security.SecurityUserPrincipal;
import com.roomify.authentication_api.service.FrontendActivityService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiPaths.AUDIT_BASE)
public class AuditController {

    private final FrontendActivityService frontendActivityService;

    public AuditController(FrontendActivityService frontendActivityService) {
        this.frontendActivityService = frontendActivityService;
    }

    @PostMapping("/frontend-activity")
    public ResponseEntity<ApiMessageResponse> ingestFrontendActivity(
            @Valid @RequestBody FrontendActivityRequest request,
            @AuthenticationPrincipal SecurityUserPrincipal principal,
            HttpServletRequest httpRequest
    ) {
        return ResponseEntity.ok(frontendActivityService.ingest(request, principal, httpRequest));
    }
}
