package com.finance_analysis.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.finance_analysis.model.PaperPosition;

@Mapper
public interface PaperPositionMapper {

    PaperPosition findByUserAndSymbol(@Param("userId") Long userId, @Param("symbol") String symbol);

    List<PaperPosition> findByUser(@Param("userId") Long userId);

    void insert(PaperPosition position);

    void update(PaperPosition position);

    void delete(@Param("id") Long id);
}
