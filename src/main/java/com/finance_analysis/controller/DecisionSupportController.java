package com.finance_analysis.controller;

import java.util.List;

import org.springframework.validation.annotation.Validated;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.finance_analysis.dto.DecisionSupportRequest;
import com.finance_analysis.dto.DecisionSupportResponse;
import com.finance_analysis.dto.UserDto;
import com.finance_analysis.service.AuthService;
import com.finance_analysis.service.DecisionSupportService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/decision-support")
@Validated
public class DecisionSupportController {

    private final DecisionSupportService decisionSupportService;
    private final AuthService authService;

    public DecisionSupportController(DecisionSupportService decisionSupportService, AuthService authService) {
        this.decisionSupportService = decisionSupportService;
        this.authService = authService;
    }

    @PostMapping
    public DecisionSupportResponse evaluate(@Valid @RequestBody DecisionSupportRequest request,
                                            @RequestHeader(value = "Authorization", required = false) String authorization) {
        UserDto user = authService.requireUser(authorization);
        return decisionSupportService.evaluateDecision(request, user.getId());
    }

    @GetMapping("/history")
    public List<DecisionSupportResponse> history(@RequestHeader(value = "Authorization", required = false) String authorization) {
        UserDto user = authService.requireUser(authorization);
        return decisionSupportService.fetchRecentHistory(user.getId());
    }

    @DeleteMapping("/history")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void resetHistory(@RequestHeader(value = "Authorization", required = false) String authorization) {
        UserDto user = authService.requireUser(authorization);
        decisionSupportService.clearHistory(user.getId());
    }
}
