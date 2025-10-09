package com.finance_analysis.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.finance_analysis.dto.DecisionSupportRequest;
import com.finance_analysis.dto.DecisionSupportResponse;
import com.finance_analysis.dto.DeepSeekDecisionResult;
import com.finance_analysis.dto.IndicatorImpactRange;
import com.finance_analysis.mapper.DecisionHistoryMapper;
import com.finance_analysis.model.DecisionHistoryRecord;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;

class DecisionSupportServiceTest {

    private DecisionSupportService service;
    private DecisionScenarioEngine scenarioEngine;
    private DeepSeekClient deepSeekClient;
    private InMemoryDecisionHistoryMapper historyMapper;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        scenarioEngine = new DecisionScenarioEngine();
        deepSeekClient = Mockito.mock(DeepSeekClient.class);
        DeepSeekDecisionResult mockResult = new DeepSeekDecisionResult();
        mockResult.setNarrative("测试叙事。");
        mockResult.setRecommendedActions(List.of("行动 A"));
        mockResult.setRisksToMonitor(List.of("风险 B"));
        Mockito.when(deepSeekClient.generateDecisionNarrative(anyString(), anyString())).thenReturn(mockResult);

        historyMapper = new InMemoryDecisionHistoryMapper();
        objectMapper = new ObjectMapper();
        objectMapper.findAndRegisterModules();

        service = new DecisionSupportService(scenarioEngine, deepSeekClient, historyMapper, objectMapper);
    }

    @Test
    void evaluateDecision_progressesTurnAndAdjustsIndicators() {
        DecisionSupportRequest firstRequest = new DecisionSupportRequest();
        firstRequest.setCompanyCode("acme");
        firstRequest.setDecisionMode(DecisionSupportRequest.DecisionMode.OPTION);
        firstRequest.setSelectedOption("market_expansion");

        DecisionSupportResponse first = service.evaluateDecision(firstRequest, 42L);
        assertThat(first.getGameState().getTurnTitle()).contains("第 1 回合");
        assertThat(first.getIndicatorImpacts()).isNotEmpty();
        String trackedIndicator = first.getIndicatorImpacts().get(0).getIndicator();
        double firstBaseline = extractBaseline(first.getIndicatorImpacts(), trackedIndicator);

        DecisionSupportRequest secondRequest = new DecisionSupportRequest();
        secondRequest.setCompanyCode("ACME");
        secondRequest.setDecisionMode(DecisionSupportRequest.DecisionMode.OPTION);
        secondRequest.setSelectedOption("market_expansion_full_send");

        DecisionSupportResponse second = service.evaluateDecision(secondRequest, 42L);
        assertThat(second.getGameState().getTurnTitle()).contains("第 2 回合");
        assertThat(second.getGameState().getChoices())
                .allSatisfy(choice -> assertThat(choice.getLabel()).contains("第3轮"));

        double secondBaseline = extractBaseline(second.getIndicatorImpacts(), trackedIndicator);
        assertThat(secondBaseline).isNotEqualTo(firstBaseline);
    }


    private double extractBaseline(List<IndicatorImpactRange> impacts, String target) {
        return impacts.stream()
                .filter(impact -> target.equals(impact.getIndicator()))
                .map(IndicatorImpactRange::getBaseline)
                .findFirst()
                .orElseThrow();
    }

    private static final class InMemoryDecisionHistoryMapper implements DecisionHistoryMapper {
        private final AtomicLong sequence = new AtomicLong(0);
        private final List<DecisionHistoryRecord> storage = new ArrayList<>();

        @Override
        public void insert(DecisionHistoryRecord record) {
            record.setId(sequence.incrementAndGet());
            storage.add(copy(record));
        }

        @Override
        public List<DecisionHistoryRecord> findRecentByUser(Long userId, int limit) {
            return storage.stream()
                    .filter(record -> record.getUserId().equals(userId))
                    .sorted(Comparator.comparing(DecisionHistoryRecord::getEvaluatedAt).reversed())
                    .limit(limit)
                    .map(InMemoryDecisionHistoryMapper::copy)
                    .toList();
        }

        @Override
        public DecisionHistoryRecord findLatestByUserAndCompany(Long userId, String companyCode) {
            return storage.stream()
                    .filter(record -> record.getUserId().equals(userId) && record.getCompanyCode().equals(companyCode))
                    .max(Comparator.comparing(DecisionHistoryRecord::getEvaluatedAt))
                    .map(InMemoryDecisionHistoryMapper::copy)
                    .orElse(null);
        }

        @Override
        public int countByUserAndCompany(Long userId, String companyCode) {
            return (int) storage.stream()
                    .filter(record -> record.getUserId().equals(userId) && record.getCompanyCode().equals(companyCode))
                    .count();
        }

        @Override
        public void deleteByUserId(Long userId) {
            storage.removeIf(record -> record.getUserId().equals(userId));
        }

        private static DecisionHistoryRecord copy(DecisionHistoryRecord source) {
            DecisionHistoryRecord target = new DecisionHistoryRecord();
            target.setId(source.getId());
            target.setUserId(source.getUserId());
            target.setCompanyCode(source.getCompanyCode());
            target.setDecisionMode(source.getDecisionMode());
            target.setScenarioKey(source.getScenarioKey());
            target.setDecisionInput(source.getDecisionInput());
            target.setResponsePayload(source.getResponsePayload());
            target.setEvaluatedAt(source.getEvaluatedAt() != null ? source.getEvaluatedAt() : LocalDateTime.now());
            return target;
        }
    }
}
