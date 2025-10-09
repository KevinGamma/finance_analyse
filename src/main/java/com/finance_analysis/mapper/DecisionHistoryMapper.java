package com.finance_analysis.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.finance_analysis.model.DecisionHistoryRecord;

@Mapper
public interface DecisionHistoryMapper {

    void insert(DecisionHistoryRecord record);

    List<DecisionHistoryRecord> findRecentByUser(@Param("userId") Long userId, @Param("limit") int limit);

    DecisionHistoryRecord findLatestByUserAndCompany(@Param("userId") Long userId,
                                                     @Param("companyCode") String companyCode);

    int countByUserAndCompany(@Param("userId") Long userId,
                              @Param("companyCode") String companyCode);

    void deleteByUserId(@Param("userId") Long userId);
}
