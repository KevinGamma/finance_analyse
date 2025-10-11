package com.finance_analysis.controller;

import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.finance_analysis.dto.PaperOrderRequest;
import com.finance_analysis.dto.PaperTradingSummary;
import com.finance_analysis.dto.UserDto;
import com.finance_analysis.service.AuthService;
import com.finance_analysis.service.PaperTradingService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/paper-trade")
@Validated
public class PaperTradingController {

    private final PaperTradingService paperTradingService;
    private final AuthService authService;

    public PaperTradingController(PaperTradingService paperTradingService,
                                  AuthService authService) {
        this.paperTradingService = paperTradingService;
        this.authService = authService;
    }

    @GetMapping("/summary")
    public PaperTradingSummary summary(@RequestHeader(value = "Authorization", required = false) String authorization,
                                       @RequestParam(value = "interval", required = false) String interval) {
        UserDto user = authService.requireUser(authorization);
        return paperTradingService.getSummary(user.getId(), interval);
    }

    @PostMapping("/orders")
    public PaperTradingSummary placeOrder(@Valid @RequestBody PaperOrderRequest request,
                                          @RequestHeader(value = "Authorization", required = false) String authorization) {
        UserDto user = authService.requireUser(authorization);
        return paperTradingService.placeOrder(user.getId(), request);
    }
}
