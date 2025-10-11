package com.finance_analysis.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.finance_analysis.model.PaperOrder;

@Mapper
public interface PaperOrderMapper {

    void insert(PaperOrder order);

    List<PaperOrder> findRecentByUser(@Param("userId") Long userId, @Param("limit") int limit);
}
