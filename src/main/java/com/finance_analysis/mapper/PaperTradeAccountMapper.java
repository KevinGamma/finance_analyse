package com.finance_analysis.mapper;

import java.math.BigDecimal;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.finance_analysis.model.PaperTradeAccount;

@Mapper
public interface PaperTradeAccountMapper {

    PaperTradeAccount findByUserId(@Param("userId") Long userId);

    void insert(PaperTradeAccount account);

    void updateBalances(@Param("id") Long id,
                        @Param("cashBalance") BigDecimal cashBalance,
                        @Param("realizedPnl") BigDecimal realizedPnl);
}
