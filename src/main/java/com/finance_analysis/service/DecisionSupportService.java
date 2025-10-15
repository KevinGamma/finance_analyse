package com.finance_analysis.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.finance_analysis.dto.DecisionBacktestSummary;
import com.finance_analysis.dto.DecisionSupportRequest;
import com.finance_analysis.dto.DecisionSupportResponse;
import com.finance_analysis.dto.DeepSeekDecisionResult;
import com.finance_analysis.dto.IndicatorImpactRange;
import com.finance_analysis.dto.StrategyGameChoice;
import com.finance_analysis.dto.StrategyGameState;
import com.finance_analysis.dto.StrategyGameStat;
import com.finance_analysis.exception.DecisionSupportException;
import com.finance_analysis.mapper.DecisionHistoryMapper;
import com.finance_analysis.model.DecisionHistoryRecord;
import com.finance_analysis.service.DecisionScenarioEngine.ScenarioMatchResult;

@Service
public class DecisionSupportService {

    private static final Logger log = LoggerFactory.getLogger(DecisionSupportService.class);
    private static final int HISTORY_LIMIT = 20;

    private static final Map<String, List<StrategyGameChoice>> SCENARIO_GAME_CHOICES = buildScenarioChoices();
    private static final List<StrategyGameChoice> DEFAULT_GAME_CHOICES = List.of(
            StrategyGameChoice.of("market_expansion", "【探索】试探新赛道", "分配小队试水，保留现金流上限", "steady", "收益慢热，但几乎没有反噬"),
            StrategyGameChoice.of("cost_reset", "【阵地】砍掉繁琐流程", "重构预算表，释放现金护甲", "bold", "成本下降明显，士气需要额外照顾"),
            StrategyGameChoice.of("ecosystem_partnership", "【联营】找同盟抱团发展", "拉上合作伙伴共享 buff", "ally", "收益取决于协同执行力"),
            StrategyGameChoice.of("reckless_publicity", "【豪赌】硬冲话题战", "把研发预算砸向整季广告战，换一次全城热度", "chaotic", "声量可能爆炸，也可能被嘲到撤退")
    );
    private static final Map<String, StrategyGameChoice> CHOICE_LOOKUP = buildChoiceLookup();

    private final DecisionScenarioEngine scenarioEngine;
    private final LLMService llmService;
    private final DecisionHistoryMapper decisionHistoryMapper;
    private final ObjectMapper objectMapper;

    public DecisionSupportService(DecisionScenarioEngine scenarioEngine,
                                  LLMService llmService,
                                  DecisionHistoryMapper decisionHistoryMapper,
                                  ObjectMapper objectMapper) {
        this.scenarioEngine = scenarioEngine;
        this.llmService = llmService;
        this.decisionHistoryMapper = decisionHistoryMapper;
        this.objectMapper = objectMapper;
        log.info("DecisionSupportService initialized with LLM provider: {}", llmService.getProviderName());
    }

    @Transactional
    public DecisionSupportResponse evaluateDecision(DecisionSupportRequest request, Long userId) {
        String normalizedCode = request.getCompanyCode().toUpperCase(Locale.ROOT);
        request.setCompanyCode(normalizedCode);

        DecisionHistoryRecord latestRecord = decisionHistoryMapper.findLatestByUserAndCompany(userId, normalizedCode);
        DecisionSupportResponse previousResponse = latestRecord != null ? mapRecord(latestRecord) : null;
        int historyCount = decisionHistoryMapper.countByUserAndCompany(userId, normalizedCode);
        int nextTurnNumber = historyCount + 1;

        ScenarioMatchResult scenarioResult = scenarioEngine.resolveScenario(request);
        StrategyGameChoice selectedChoice = resolveSelectedChoice(request);
        List<IndicatorImpactRange> baseImpacts = scenarioEngine.buildIndicatorImpacts(scenarioResult, request);
        List<IndicatorImpactRange> adjustedImpacts = adjustIndicatorImpacts(baseImpacts, previousResponse, selectedChoice, nextTurnNumber);
        DecisionBacktestSummary backtestSummary = scenarioEngine.runBacktest(scenarioResult);

        String systemPrompt = buildSystemPrompt();
        String userPrompt = buildUserPrompt(request, scenarioResult, adjustedImpacts, backtestSummary);
        DeepSeekDecisionResult llmResult = llmService.generateDecisionNarrative(systemPrompt, userPrompt);

        DecisionSupportResponse response = new DecisionSupportResponse();
        response.setCompanyCode(normalizedCode);
        response.setDecisionMode(request.getDecisionMode());
        response.setScenarioKey(scenarioResult.scenarioKey());
        response.setScenarioName(scenarioResult.scenarioName());
        response.setScenarioNarrative(scenarioResult.scenarioNarrative());
        response.setIndicatorImpacts(adjustedImpacts);
        response.setBacktestSummary(backtestSummary);
        response.setLlmNarrative(llmResult.getNarrative());
        response.setRecommendedActions(llmResult.getRecommendedActions());
        response.setRisksToMonitor(llmResult.getRisksToMonitor());
        response.setGameState(buildGameState(scenarioResult, adjustedImpacts, backtestSummary, llmResult, nextTurnNumber, selectedChoice));
        response.setEvaluatedAt(LocalDateTime.now());

        persistHistory(request, response, userId);
        return response;
    }


    private StrategyGameChoice resolveSelectedChoice(DecisionSupportRequest request) {
        if (request.getDecisionMode() != DecisionSupportRequest.DecisionMode.OPTION) {
            return null;
        }
        String optionId = request.getSelectedOption();
        if (optionId == null || optionId.isBlank()) {
            return null;
        }
        return copyChoice(CHOICE_LOOKUP.get(optionId));
    }

    private List<IndicatorImpactRange> adjustIndicatorImpacts(List<IndicatorImpactRange> baseImpacts,
                                                              DecisionSupportResponse previousResponse,
                                                              StrategyGameChoice selectedChoice,
                                                              int turnNumber) {
        Map<String, IndicatorImpactRange> previousMap = new HashMap<>();
        if (previousResponse != null && previousResponse.getIndicatorImpacts() != null) {
            for (IndicatorImpactRange impact : previousResponse.getIndicatorImpacts()) {
                if (impact.getIndicator() != null) {
                    previousMap.put(impact.getIndicator(), impact);
                }
            }
        }
        List<IndicatorImpactRange> adjusted = new ArrayList<>(baseImpacts.size());
        for (IndicatorImpactRange impact : baseImpacts) {
            IndicatorImpactRange previous = previousMap.get(impact.getIndicator());
            adjusted.add(adjustImpact(impact, previous, selectedChoice, turnNumber));
        }
        return adjusted;
    }

    private IndicatorImpactRange adjustImpact(IndicatorImpactRange template,
                                              IndicatorImpactRange previous,
                                              StrategyGameChoice selectedChoice,
                                              int turnNumber) {
        double minBound = template.getExpectedMin();
        double maxBound = template.getExpectedMax();
        double baseline = template.getBaseline();
        if (previous != null) {
            minBound = Math.min(minBound, previous.getExpectedMin());
            maxBound = Math.max(maxBound, previous.getExpectedMax());
            baseline = previous.getBaseline();
        }

        double momentum = computeIndicatorMomentum(selectedChoice, template.getIndicator(), turnNumber);
        double upwardRoom = Math.max(0.0, maxBound - baseline);
        double downwardRoom = Math.max(0.0, baseline - minBound);
        double drift = momentum >= 0 ? upwardRoom * momentum : -downwardRoom * Math.abs(momentum);
        double cadenceBias = ((turnNumber - 1) % 4 - 1.5) * 0.05 * (maxBound - minBound);

        double newBaseline = clampDouble(baseline + drift + cadenceBias, minBound, maxBound);

        double spanFactor = 0.45 + 0.08 * Math.abs(momentum);
        double window = (maxBound - minBound) * spanFactor;
        double half = window / 2.0;
        double newMin = clampDouble(newBaseline - half, minBound, newBaseline);
        double newMax = clampDouble(newBaseline + half, newBaseline, maxBound);

        if (Math.abs(newMax - newMin) < 1e-4) {
            double fallbackWindow = Math.max((maxBound - minBound) * 0.1, 0.01);
            newMin = clampDouble(newBaseline - fallbackWindow, minBound, newBaseline);
            newMax = clampDouble(newBaseline + fallbackWindow, newBaseline, maxBound);
        }

        IndicatorImpactRange adjusted = new IndicatorImpactRange();
        adjusted.setIndicator(template.getIndicator());
        adjusted.setSentiment(template.getSentiment());
        adjusted.setUnits(template.getUnits());
        adjusted.setBaseline(round(newBaseline));
        adjusted.setExpectedMin(round(newMin));
        adjusted.setExpectedMax(round(newMax));
        return adjusted;
    }

    
    @Transactional(readOnly = true)
    public List<DecisionSupportResponse> fetchRecentHistory(Long userId) {
        List<DecisionHistoryRecord> records = decisionHistoryMapper.findRecentByUser(userId, HISTORY_LIMIT);
        return records.stream().map(this::mapRecord).collect(Collectors.toList());
    }

    @Transactional
    public void clearHistory(Long userId) {
        decisionHistoryMapper.deleteByUserId(userId);
    }

    private void persistHistory(DecisionSupportRequest request, DecisionSupportResponse response, Long userId) {
        DecisionHistoryRecord record = new DecisionHistoryRecord();
        record.setUserId(userId);
        record.setCompanyCode(response.getCompanyCode());
        record.setDecisionMode(response.getDecisionMode().name());
        record.setScenarioKey(response.getScenarioKey());
        record.setDecisionInput(resolveDecisionInput(request));
        record.setEvaluatedAt(response.getEvaluatedAt());
        record.setResponsePayload(writePayload(response));
        decisionHistoryMapper.insert(record);
        response.setId(record.getId());
    }

    private DecisionSupportResponse mapRecord(DecisionHistoryRecord record) {
        try {
            DecisionSupportResponse response = objectMapper.readValue(record.getResponsePayload(), DecisionSupportResponse.class);
            response.setId(record.getId());
            return response;
        } catch (JsonProcessingException ex) {
            log.warn("Failed to deserialize decision history payload for record {}", record.getId(), ex);
            DecisionSupportResponse fallback = new DecisionSupportResponse();
            fallback.setId(record.getId());
            fallback.setCompanyCode(record.getCompanyCode());
            fallback.setScenarioKey(record.getScenarioKey());
            fallback.setDecisionMode(DecisionSupportRequest.DecisionMode.valueOf(record.getDecisionMode()));
            fallback.setLlmNarrative("历史记录解析失败，已保留原始数据");
            fallback.setEvaluatedAt(record.getEvaluatedAt());
            fallback.setRecommendedActions(Collections.emptyList());
            fallback.setRisksToMonitor(Collections.emptyList());
            return fallback;
        }
    }

    private String writePayload(DecisionSupportResponse response) {
        try {
            return objectMapper.writeValueAsString(response);
        } catch (JsonProcessingException ex) {
            throw new DecisionSupportException("Failed to serialize decision payload", ex);
        }
    }

    private String resolveDecisionInput(DecisionSupportRequest request) {
        if (request.getDecisionMode() == DecisionSupportRequest.DecisionMode.OPTION) {
            return request.getSelectedOption();
        }
        return request.getFreeFormInput();
    }

    private String buildSystemPrompt() {
        return "You are the team's strategic tabletop RPG master, turning business decisions into concise story beats. " +
                "Keep the tone light and playful, as if guiding a tabletop session. " +
                "All output fields (narrative, recommended_actions, risks_to_monitor) must be written entirely in Simplified Chinese (\u7b80\u4f53\u4e2d\u6587) with no English or pinyin. " +
                "Provide 2-3 narrative paragraphs plus recommended_actions and risks_to_monitor lists so players understand the situation. " +
                "Return everything as a JSON object.";
    }

    private String buildUserPrompt(DecisionSupportRequest request,
                                   ScenarioMatchResult scenarioResult,
                                   List<IndicatorImpactRange> impacts,
                                   DecisionBacktestSummary backtestSummary) {
        StringBuilder builder = new StringBuilder();
        builder.append("公司代号：").append(request.getCompanyCode().toUpperCase(Locale.ROOT)).append("\n");
        builder.append("指令模式：").append(request.getDecisionMode()).append("\n");
        if (request.getDecisionMode() == DecisionSupportRequest.DecisionMode.OPTION) {
            builder.append("选中的剧情选项：").append(request.getSelectedOption()).append("\n");
        } else {
            builder.append("自定义指令：").append(request.getFreeFormInput()).append("\n");
        }
        builder.append("匹配场景：").append(scenarioResult.scenarioName()).append("\n");
        builder.append("场景叙事：").append(scenarioResult.scenarioNarrative()).append("\n");

        builder.append("关键指标区间：\n");
        for (IndicatorImpactRange impact : impacts) {
            builder.append("- ")
                    .append(impact.getIndicator())
                    .append("｜倾向：").append(impact.getSentiment())
                    .append("｜基准：").append(impact.getBaseline())
                    .append("｜下界：").append(impact.getExpectedMin())
                    .append("｜上界：").append(impact.getExpectedMax())
                    .append("｜单位：").append(impact.getUnits())
                    .append("\n");
        }

        builder.append("历史回测摘要：\n");
        builder.append("- 最佳窗口：").append(backtestSummary.getBestWindow().getWindowPeriod())
                .append("，累计回报：").append(backtestSummary.getBestWindow().getCumulativeReturn())
                .append("，年化回报：").append(backtestSummary.getBestWindow().getAnnualizedReturn()).append("\n");
        builder.append("- 中位窗口：").append(backtestSummary.getMedianWindow().getWindowPeriod())
                .append("，累计回报：").append(backtestSummary.getMedianWindow().getCumulativeReturn())
                .append("，年化回报：").append(backtestSummary.getMedianWindow().getAnnualizedReturn()).append("\n");
        builder.append("- 最差窗口：").append(backtestSummary.getWorstWindow().getWindowPeriod())
                .append("，累计回报：").append(backtestSummary.getWorstWindow().getCumulativeReturn())
                .append("，年化回报：").append(backtestSummary.getWorstWindow().getAnnualizedReturn()).append("\n");
        builder.append("- 胜率：").append(backtestSummary.getHitRate())
                .append("，年化波动：").append(backtestSummary.getAnnualizedVolatility())
                .append("，最大回撤：").append(backtestSummary.getMaxDrawdown())
                .append("，置信描述：").append(backtestSummary.getConfidenceDescription()).append("\n");
        builder.append("请务必返回JSON：{\"narrative\":[], \"recommended_actions\":[], \"risks_to_monitor\":[]}\n");
        return builder.toString();
    }

    private StrategyGameState buildGameState(ScenarioMatchResult scenarioResult,
                                             List<IndicatorImpactRange> impacts,
                                             DecisionBacktestSummary backtestSummary,
                                             DeepSeekDecisionResult llmResult,
                                             int turnNumber,
                                             StrategyGameChoice lastChoice) {
        StrategyGameState state = new StrategyGameState();
        state.setTurnTitle(String.format(Locale.ROOT, "\u7b2c %d \u56de\u5408 \u00b7 %s", turnNumber, scenarioResult.scenarioName()));
        state.setSituationSummary(buildSituationSummary(scenarioResult, turnNumber, lastChoice));
        state.setMomentumSummary(buildMomentumSummary(backtestSummary, turnNumber, lastChoice));
        state.setGmTip(extractGmTip(llmResult != null ? llmResult.getNarrative() : null, lastChoice));

        List<StrategyGameStat> stats = impacts.stream()
                .limit(4)
                .map(this::toGameStat)
                .collect(Collectors.toCollection(ArrayList::new));
        if (stats.isEmpty()) {
            stats.add(StrategyGameStat.of("\u73b0\u91d1\u6d41\u62a4\u76fe", "\u97e7\u6027", "\u5f85\u66f4\u65b0", "\u5c1a\u65e0\u63b7\u9ab0\u7ed3\u679c", 50));
        }
        state.setStats(stats);
        state.setChoices(buildNextChoices(scenarioResult.scenarioKey(), lastChoice, turnNumber + 1));
        return state;
    }

        private List<StrategyGameChoice> resolveGameChoices(String scenarioKey) {
        List<StrategyGameChoice> source = SCENARIO_GAME_CHOICES.getOrDefault(scenarioKey, DEFAULT_GAME_CHOICES);
        return source.stream()
                .map(DecisionSupportService::copyChoice)
                .collect(Collectors.toCollection(ArrayList::new));
    }


    private StrategyGameStat toGameStat(IndicatorImpactRange impact) {
        String current = formatValue(impact.getBaseline(), impact.getUnits());
        String projected = formatValue(impact.getExpectedMin(), impact.getUnits()) + " ~ " + formatValue(impact.getExpectedMax(), impact.getUnits());
        int momentum = computeMomentum(impact);
        return StrategyGameStat.of(impact.getIndicator(), impact.getSentiment(), current, projected, momentum);
    }

            private String buildMomentumSummary(DecisionBacktestSummary summary, int turnNumber, StrategyGameChoice lastChoice) {
        if (summary == null) {
            return String.format(Locale.ROOT, "\u7b2c %d \u56de\u5408\uff1a\u5386\u53f2\u63b7\u9ab0\u8bb0\u5f55\u4e0d\u8db3\uff0c\u672c\u56de\u5408\u9760\u76f4\u89c9\u5566", turnNumber);
        }
        String best = summary.getBestWindow() != null ? formatPercent(summary.getBestWindow().getCumulativeReturn()) : "-";
        String worst = summary.getWorstWindow() != null ? formatPercent(summary.getWorstWindow().getCumulativeReturn()) : "-";
        String hit = formatPercent(summary.getHitRate());
        String drawdown = formatPercent(summary.getMaxDrawdown());
        String line = String.format(Locale.ROOT, "\u6218\u7ee9\u56de\u987e\uff1a\u6700\u4f18 %s / \u6700\u5dee %s / \u80dc\u7387 %s / \u56de\u64a4 %s", best, worst, hit, drawdown);
        if (lastChoice != null) {
            line = line + " \u00b7 \u4e0a\u8f6e\u6307\u4ee4[" + summarizeChoice(lastChoice) + "]\u5f71\u54cd\u5ef6\u7eed";
        }
        return String.format(Locale.ROOT, "\u7b2c %d \u56de\u5408\u8d70\u52bf\uff1a%s", turnNumber, line);
    }

        private String extractGmTip(String narrative, StrategyGameChoice lastChoice) {
        String base;
        if (narrative == null || narrative.isBlank()) {
            base = "GM \u63d0\u793a\uff1a\u6545\u4e8b\u521a\u521a\u5f00\u59cb\uff0c\u8bd5\u7740\u629b\u51fa\u4e00\u4e2a\u5927\u80c6\u6307\u4ee4\u5427";
        } else {
            String sanitized = narrative.strip();
            int newline = sanitized.indexOf('\n');
            if (newline >= 0) {
                sanitized = sanitized.substring(0, newline).trim();
            }
            int period = sanitized.indexOf('\u3002');
            if (period > 0) {
                sanitized = sanitized.substring(0, period + 1);
            }
            base = "GM \u63d0\u793a\uff1a" + sanitized;
        }
        if (lastChoice != null) {
            base = base + " \u00b7 \u4e0a\u8f6e\u6267\u884c[" + summarizeChoice(lastChoice) + "]";
        }
        return base;
    }

    private String formatValue(double value, String units) {
        if ("%".equals(units)) {
            return formatPercent(value);
        }
        if ("turns".equalsIgnoreCase(units)) {
            return String.format(Locale.ROOT, "%.2fx", value);
        }
        if (units == null || units.isBlank()) {
            return String.format(Locale.ROOT, "%.2f", value);
        }
        return String.format(Locale.ROOT, "%.2f %s", value, units);
    }

    private String formatPercent(double value) {
        if (Double.isNaN(value)) {
            return "-";
        }
        return String.format(Locale.ROOT, "%.1f%%", value * 100.0);
    }

    private int computeMomentum(IndicatorImpactRange impact) {
        double tilt = impact.getExpectedMax() - impact.getBaseline();
        double swing = impact.getExpectedMax() - impact.getExpectedMin();
        double score = 50.0 + tilt * 100.0 + swing * 40.0;
        return clamp((int) Math.round(score), 5, 95);
    }

    private int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    private double clampDouble(double value, double min, double max) {
        if (Double.isNaN(value)) {
            return min;
        }
        if (Double.isInfinite(value)) {
            return value > 0 ? max : min;
        }
        return Math.max(min, Math.min(max, value));
    }

    private double round(double value) {
        return Math.round(value * 1000.0) / 1000.0;
    }

    private double computeIndicatorMomentum(StrategyGameChoice selectedChoice, String indicator, int turnNumber) {
        double base = 0.28;
        String tone = selectedChoice != null ? selectedChoice.getTone() : null;
        if (tone != null) {
            switch (tone) {
                case "bold" -> base = 0.55;
                case "ally" -> base = 0.48;
                case "steady" -> base = 0.33;
                case "chaotic" -> base = (turnNumber % 2 == 0) ? -0.42 : 0.42;
                default -> base = 0.30;
            }
        }
        int indicatorCode = indicator != null ? indicator.hashCode() : 0;
        double indicatorBias = ((indicatorCode & 0x0F) / 15.0) * 0.12 - 0.06;
        double cadence = ((turnNumber - 1) % 3 - 1) * 0.06;
        double momentum = base + indicatorBias + cadence;
        return clampDouble(momentum, -0.60, 0.60);
    }

        private String buildSituationSummary(ScenarioMatchResult scenarioResult,
                                         int turnNumber,
                                         StrategyGameChoice lastChoice) {
        String narrative = scenarioResult.scenarioNarrative();
        if (lastChoice != null) {
            return String.format(Locale.ROOT, "[\u7b2c %d \u56de\u5408] \u5f53\u524d\u5c40\u9762\uff1a%s \u00b7 \u4e0a\u4e00\u6307\u4ee4[" + summarizeChoice(lastChoice) + "]\u6b63\u5728\u53d1\u917f\u3002", turnNumber, narrative);
        }
        return String.format(Locale.ROOT, "[\u7b2c %d \u56de\u5408] \u5f53\u524d\u5c40\u9762\uff1a%s", turnNumber, narrative);
    }

        private List<StrategyGameChoice> buildNextChoices(String scenarioKey,
                                                      StrategyGameChoice lastChoice,
                                                      int nextTurnNumber) {
        List<StrategyGameChoice> base = resolveGameChoices(scenarioKey);
        if (base.isEmpty()) {
            return base;
        }
        String suffix = String.format(Locale.ROOT, " \u00b7 \u7b2c%d\u8f6e", Math.max(1, nextTurnNumber));
        List<StrategyGameChoice> refreshed = new ArrayList<>(base.size());
        for (StrategyGameChoice choice : base) {
            String label = choice.getLabel() != null ? choice.getLabel() : "";
            if (!label.contains("\u7b2c" + nextTurnNumber + "\u8f6e")) {
                label = label + suffix;
            }
            String description = choice.getDescription() != null ? choice.getDescription() : "";
            if (lastChoice != null) {
                if (lastChoice.getId() != null && lastChoice.getId().equals(choice.getId())) {
                    description = "\u6301\u7eed\u63a8\u8fdb\uff1a" + description;
                } else {
                    description = description + " \u00b7 \u627f\u63a5\u4e0a\u4e00\u8f6e[" + summarizeChoice(lastChoice) + "]";
                }
            }
            String consequence = choice.getConsequence() != null ? choice.getConsequence() : "";
            consequence = tweakConsequence(consequence, lastChoice != null ? lastChoice.getTone() : null);
            refreshed.add(StrategyGameChoice.of(choice.getId(), label, description, choice.getTone(), consequence));
        }
        if (lastChoice != null) {
            refreshed.sort((left, right) -> {
                if (left.getId() != null && left.getId().equals(lastChoice.getId())) {
                    return 1;
                }
                if (right.getId() != null && right.getId().equals(lastChoice.getId())) {
                    return -1;
                }
                return 0;
            });
        }
        if (!refreshed.isEmpty()) {
            int rotation = Math.abs(nextTurnNumber) % refreshed.size();
            if (rotation != 0) {
                Collections.rotate(refreshed, rotation);
            }
        }
        return refreshed;
    }

        private String summarizeChoice(StrategyGameChoice choice) {
        if (choice == null || choice.getLabel() == null) {
            return "";
        }
        String label = choice.getLabel().trim();
        int open = label.indexOf('\u3010');
        int close = label.indexOf('\u3011');
        if (open >= 0 && close > open) {
            return label.substring(open + 1, close);
        }
        return label.replace("\u00b7", "").trim();
    }

    private String tweakConsequence(String consequence, String previousTone) {
        if (previousTone == null || previousTone.isBlank()) {
            return consequence;
        }
        return switch (previousTone) {
            case "bold" -> consequence + " \u00b7 \u4e0a\u8f6e\u731b\u653b\u540e\uff0c\u73b0\u91d1\u6d41\u6ce2\u52a8\u9700\u5173\u6ce8\u3002";
            case "steady" -> consequence + " \u00b7 \u7a33\u5065\u8282\u594f\u53cc\u91cd\u53e0\u52a0\uff0c\u6267\u884c\u6210\u672c\u66f4\u53ef\u63a7\u3002";
            case "ally" -> consequence + " \u00b7 \u8054\u76df\u6548\u679c\u5ef6\u7eed\uff0c\u53ef\u7ee7\u7eed\u653e\u5927\u534f\u540c\u3002";
            case "chaotic" -> consequence + " \u00b7 \u4e0a\u8f6e\u6ce2\u52a8\u5c1a\u672a\u5e73\u5e73\uff0c\u9700\u6ce8\u610f\u9884\u7559\u7f13\u51b2\u6848\u3002";
            default -> consequence;
        };
    }

    private static StrategyGameChoice copyChoice(StrategyGameChoice choice) {
        if (choice == null) {
            return null;
        }
        return StrategyGameChoice.of(choice.getId(), choice.getLabel(), choice.getDescription(), choice.getTone(), choice.getConsequence());
    }

    private static Map<String, StrategyGameChoice> buildChoiceLookup() {
        Map<String, StrategyGameChoice> lookup = new HashMap<>();
        for (StrategyGameChoice choice : DEFAULT_GAME_CHOICES) {
            lookup.put(choice.getId(), choice);
        }
        for (List<StrategyGameChoice> choices : SCENARIO_GAME_CHOICES.values()) {
            for (StrategyGameChoice choice : choices) {
                lookup.put(choice.getId(), choice);
            }
        }
        return Collections.unmodifiableMap(lookup);
    }

    private static Map<String, List<StrategyGameChoice>> buildScenarioChoices() {
        Map<String, List<StrategyGameChoice>> map = new HashMap<>();
        map.put("EMERGING_MARKET_EXPANSION", List.of(
                StrategyGameChoice.of("market_expansion_full_send", "【猛攻】全力攻城", "倾尽当季预算抢占新城，把骰子交给市场", "bold", "成功=市场占比飙升，失败=现金见底"),
                StrategyGameChoice.of("market_expansion_patrol", "【侦查】试点分支营", "派出轻量小队先摸清口碑，再慢慢扩张", "steady", "增长较缓，但风险可控"),
                StrategyGameChoice.of("market_expansion_pull_back", "【冒进】仓促铺货", "跳过本地化流程直接开张，赌对手反应慢", "chaotic", "短期销量或许冲高，售后抱怨概率暴增")
        ));
        map.put("EFFICIENCY_RESET", List.of(
                StrategyGameChoice.of("cost_reset_hardcore", "【硬核】刀刀见骨瘦身", "冻结非核心项目，重新洗牌岗位", "bold", "费用大降，但流失风险拉满"),
                StrategyGameChoice.of("cost_reset_tooling", "【工具】给团队换装备", "引入自动化工具，让流程效率提升", "steady", "推进需培训，但效果可持续"),
                StrategyGameChoice.of("cost_reset_morale_hit", "【失误】盲目缩减服务", "砍掉关键支援岗，短期看似节流", "chaotic", "客户体验跌落，可能直接丢单")
        ));
        map.put("TECH_ECOSYSTEM_PARTNERSHIP", List.of(
                StrategyGameChoice.of("ecosystem_partnership_flagship", "【联名】打造旗舰合体技", "与头部伙伴共推旗舰方案，拉高曝光", "ally", "协同复杂，但成功时品牌声量爆棚"),
                StrategyGameChoice.of("ecosystem_partnership_data_dive", "【数仓】开放数据接口", "共享关键数据换来联营洞察", "bold", "洞察加深，但要守住隐私边界"),
                StrategyGameChoice.of("ecosystem_partnership_deal_with_devils", "【险约】为了资源签霸王条款", "接受苛刻条件换渠道", "chaotic", "短期资源到位，长期利润被挤压")
        ));
        map.put("SUPPLY_CHAIN_RESILIENCE", List.of(
                StrategyGameChoice.of("supply_chain_integration_vertical", "【整合】收购上游工厂", "投入资金锁定关键原料，打造专属产线", "bold", "成本高企但供应稳定"),
                StrategyGameChoice.of("supply_chain_integration_dual_source", "【平衡】双供应点开局", "签下本地与海外伙伴降低断供风险", "steady", "管理复杂但韧性提升"),
                StrategyGameChoice.of("supply_chain_integration_cut_corners", "【冒险】压低质检节奏", "缩短质检换交付速度", "chaotic", "短期交付加速，翻车概率暴增")
        ));
        return Collections.unmodifiableMap(map);
    }
}
