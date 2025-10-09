package com.finance_analysis.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.springframework.stereotype.Component;

import com.finance_analysis.dto.DecisionBacktestSummary;
import com.finance_analysis.dto.DecisionBacktestWindow;
import com.finance_analysis.dto.DecisionSupportRequest;
import com.finance_analysis.dto.DecisionSupportRequest.DecisionMode;
import com.finance_analysis.dto.IndicatorImpactRange;
import com.finance_analysis.exception.DecisionSupportException;

@Component
public class DecisionScenarioEngine {

    private static final Map<String, ScenarioDefinition> SCENARIOS = buildScenarios();
    private static final Map<String, String> OPTION_TO_SCENARIO = buildOptionToScenario();

    public ScenarioMatchResult resolveScenario(DecisionSupportRequest request) {
        if (request.getDecisionMode() == DecisionMode.OPTION) {
            return resolveFromOption(request);
        }
        return resolveFromFreeForm(request);
    }

    public List<IndicatorImpactRange> buildIndicatorImpacts(ScenarioMatchResult result, DecisionSupportRequest request) {
        ScenarioDefinition scenario = result.definition();
        List<String> priority = request.getPriorityIndicators() != null ? request.getPriorityIndicators() : Collections.emptyList();
        List<String> objectives = request.getStrategicObjectives() != null ? request.getStrategicObjectives() : Collections.emptyList();

        List<IndicatorImpactRange> impacts = new ArrayList<>();
        for (IndicatorTemplate template : scenario.indicators()) {
            double amplification = priority.stream().anyMatch(it -> it.equalsIgnoreCase(template.name())) ? 1.15 : 1.0;
            double objectiveTilt = objectives.stream().anyMatch(it -> it.equalsIgnoreCase(template.mood())) ? 1.05 : 1.0;

            double expectedMax = template.baseline() + template.positiveShift() * amplification * objectiveTilt;
            double expectedMin = template.baseline() + template.negativeShift() * amplification;

            impacts.add(new IndicatorImpactRange(
                    template.displayName(),
                    template.moodDisplay(),
                    round(template.baseline()),
                    round(expectedMin),
                    round(expectedMax),
                    template.units()
            ));
        }
        impacts.sort((a, b) -> a.getIndicator().compareToIgnoreCase(b.getIndicator()));
        return impacts;
    }

    public DecisionBacktestSummary runBacktest(ScenarioMatchResult result) {
        ScenarioDefinition scenario = result.definition();
        BacktestStats stats = scenario.backtest();

        DecisionBacktestSummary summary = new DecisionBacktestSummary();
        summary.setScenarioName(scenario.displayName());
        summary.setWindowMonths(stats.windowMonths());
        summary.setBestCumulativeReturn(round(stats.bestReturn()));
        summary.setMedianCumulativeReturn(round(stats.medianReturn()));
        summary.setWorstCumulativeReturn(round(stats.worstReturn()));
        summary.setHitRate(round(stats.hitRate()));
        summary.setAnnualizedVolatility(round(stats.volatility()));
        summary.setMaxDrawdown(round(stats.drawdown()));
        summary.setConfidenceDescription(stats.confidence());

        summary.setBestWindow(new DecisionBacktestWindow(stats.bestLabel(), round(stats.bestReturn()), round(stats.bestAnnual())));
        summary.setMedianWindow(new DecisionBacktestWindow(stats.medianLabel(), round(stats.medianReturn()), round(stats.medianAnnual())));
        summary.setWorstWindow(new DecisionBacktestWindow(stats.worstLabel(), round(stats.worstReturn()), round(stats.worstAnnual())));
        return summary;
    }

    private ScenarioMatchResult resolveFromOption(DecisionSupportRequest request) {
        String option = request.getSelectedOption();
        if (option == null || option.isBlank()) {
            throw new DecisionSupportException("Selected option is required for OPTION mode");
        }
        String key = OPTION_TO_SCENARIO.get(option.toLowerCase(Locale.ROOT));
        if (key == null) {
            throw new DecisionSupportException("Unknown decision option: " + option);
        }
        ScenarioDefinition definition = scenarioByKey(key);
        return new ScenarioMatchResult(definition, List.of("option:" + option));
    }

    private ScenarioMatchResult resolveFromFreeForm(DecisionSupportRequest request) {
        String input = request.getFreeFormInput() != null ? request.getFreeFormInput().toLowerCase(Locale.ROOT) : "";
        ScenarioDefinition best = null;
        int bestScore = -1;
        List<String> matched = new ArrayList<>();

        for (ScenarioDefinition definition : SCENARIOS.values()) {
            int score = 0;
            List<String> hits = new ArrayList<>();
            for (String keyword : definition.keywords()) {
                if (input.contains(keyword)) {
                    score += 2;
                    hits.add(keyword);
                }
            }
            if (score > bestScore) {
                bestScore = score;
                best = definition;
                matched = hits;
            }
        }

        if (best == null) {
            best = scenarioByKey("EMERGING_MARKET_EXPANSION");
        }
        return new ScenarioMatchResult(best, matched);
    }

    private ScenarioDefinition scenarioByKey(String key) {
        ScenarioDefinition definition = SCENARIOS.get(key);
        if (definition == null) {
            throw new DecisionSupportException("Unknown scenario key: " + key);
        }
        return definition;
    }

    private static Map<String, ScenarioDefinition> buildScenarios() {
        Map<String, ScenarioDefinition> map = new HashMap<>();
        map.put("EMERGING_MARKET_EXPANSION", new ScenarioDefinition(
                "EMERGING_MARKET_EXPANSION",
                "\u65b0\u5174\u5e02\u573a\u5f00\u8352\u884c\u52a8",
                "\u524d\u7ebf\u5c0f\u961f\u6b63\u5728\u6d4b\u8bd5\u65b0\u5e02\u573a\u7684\u6e20\u9053\uff0c\u9884\u7b97\u7d27\u5f20\u4f46\u589e\u957f\u7a7a\u95f4\u8bf1\u4eba\u3002",
                List.of(
                        new IndicatorTemplate("Revenue Growth", "\u6536\u5165\u589e\u957f", "Expansion", "\u6269\u5f20", 0.12, 0.06, -0.03, "%"),
                        new IndicatorTemplate("Market Share", "\u5e02\u573a\u4efd\u989d", "Expansion", "\u6269\u5f20", 0.07, 0.04, -0.02, "%"),
                        new IndicatorTemplate("Free Cash Flow", "\u81ea\u7531\u73b0\u91d1\u6d41", "Resilience", "\u97e7\u6027", 0.04, 0.025, -0.015, "%"),
                        new IndicatorTemplate("Customer Acquisition Cost", "\u83b7\u5ba2\u6210\u672c", "Efficiency", "\u6548\u7387", 0.22, -0.035, 0.03, "%")
                ),
                List.of("market", "expansion", "growth", "\u5f00\u62d3", "\u65b0\u5174"),
                new BacktestStats(
                        12,
                        "2018-01 ~ 2018-12", 0.32, 0.41,
                        "2017-03 ~ 2018-02", 0.18, 0.24,
                        "2015-05 ~ 2016-04", -0.12, -0.15,
                        0.63,
                        0.21,
                        0.18,
                        "\u547d\u4e2d\u7387\u4e0d\u9519\uff0c\u4f46\u8bf7\u914d\u5408\u6b62\u635f\u3002"
                )));
        map.put("EFFICIENCY_RESET", new ScenarioDefinition(
                "EFFICIENCY_RESET",
                "\u6548\u7387\u91cd\u6784\u4e0e\u6210\u672c\u590d\u4f4d",
                "\u7ecf\u8425\u56e2\u961f\u51c6\u5907\u6380\u8d77\u5185\u90e8\u6548\u7387\u9769\u547d\uff0c\u6d41\u7a0b\u4f18\u5316\u4e0e\u81ea\u52a8\u5316\u662f\u4e3b\u65cb\u5f8b\u3002",
                List.of(
                        new IndicatorTemplate("Operating Expense Ratio", "\u8fd0\u8425\u8d39\u7528\u7387", "Efficiency", "\u6548\u7387", 0.62, -0.05, 0.03, "%"),
                        new IndicatorTemplate("EBITDA Margin", "EBITDA \u5229\u6da6\u7387", "Resilience", "\u97e7\u6027", 0.18, 0.035, -0.02, "%"),
                        new IndicatorTemplate("Working Capital Turns", "\u8425\u8fd0\u8d44\u672c\u5468\u8f6c", "Efficiency", "\u6548\u7387", 6.2, 0.7, -0.4, "turns"),
                        new IndicatorTemplate("Automation Coverage", "\u81ea\u52a8\u5316\u8986\u76d6\u7387", "Expansion", "\u6269\u5f20", 0.35, 0.14, -0.05, "%")
                ),
                List.of("efficiency", "cost", "automation", "reset", "\u7626\u8eab"),
                new BacktestStats(
                        12,
                        "2019-02 ~ 2020-01", 0.22, 0.27,
                        "2017-06 ~ 2018-05", 0.15, 0.18,
                        "2015-01 ~ 2015-12", -0.08, -0.1,
                        0.58,
                        0.19,
                        0.14,
                        "\u7a33\u5b9a\u4f46\u9700\u8981\u517c\u987e\u58eb\u6c14\u7ef4\u62a4\u3002"
                )));
        map.put("TECH_ECOSYSTEM_PARTNERSHIP", new ScenarioDefinition(
                "TECH_ECOSYSTEM_PARTNERSHIP",
                "\u751f\u6001\u8054\u540d\u4e0e\u4ea7\u54c1\u5171\u521b",
                "\u6211\u4eec\u6b63\u62c9\u62e2\u5173\u952e\u4f19\u4f34\u5171\u5efa\u4ea7\u54c1\u77e9\u9635\uff0c\u6570\u636e\u5171\u4eab\u548c\u8054\u540d\u63a8\u5e7f\u5373\u5c06\u4e0a\u7ebf\u3002",
                List.of(
                        new IndicatorTemplate("Joint Pipeline Velocity", "\u8054\u5408\u7ba1\u9053\u63a8\u8fdb\u901f\u5ea6", "Expansion", "\u6269\u5f20", 0.16, 0.09, -0.04, "%"),
                        new IndicatorTemplate("Cross-Sell Rate", "\u4ea4\u53c9\u9500\u552e\u7387", "Expansion", "\u6269\u5f20", 0.19, 0.08, -0.035, "%"),
                        new IndicatorTemplate("Innovation Throughput", "\u521b\u65b0\u4ea7\u51fa\u6548\u7387", "Expansion", "\u6269\u5f20", 0.11, 0.07, -0.03, "%"),
                        new IndicatorTemplate("Ecosystem Dependency", "\u751f\u6001\u4f9d\u8d56\u5ea6", "Resilience", "\u97e7\u6027", 0.28, 0.02, -0.05, "%")
                ),
                List.of("partner", "ecosystem", "alliance", "\u8054\u5408", "\u5171\u5efa"),
                new BacktestStats(
                        12,
                        "2020-04 ~ 2021-03", 0.29, 0.34,
                        "2018-07 ~ 2019-06", 0.21, 0.25,
                        "2016-01 ~ 2016-12", -0.09, -0.12,
                        0.67,
                        0.23,
                        0.16,
                        "\u4e00\u65e6\u6267\u884c\u5230\u4f4d\uff0c\u957f\u671f\u590d\u5229\u663e\u8457\u3002"
                )));
        map.put("SUPPLY_CHAIN_RESILIENCE", new ScenarioDefinition(
                "SUPPLY_CHAIN_RESILIENCE",
                "\u4f9b\u5e94\u94fe\u62a4\u57ce\u4e0e\u7eb5\u5411\u6574\u5408",
                "\u9762\u5bf9\u5916\u90e8\u4e0d\u786e\u5b9a\u6027\uff0c\u56e2\u961f\u8ba1\u5212\u9501\u5b9a\u5173\u952e\u4e0a\u6e38\u5e76\u4fdd\u6301\u53cc\u6e90\u7b56\u7565\u3002",
                List.of(
                        new IndicatorTemplate("Supply Assurance", "\u4f9b\u5e94\u4fdd\u969c\u5ea6", "Resilience", "\u97e7\u6027", 0.31, 0.12, -0.04, "%"),
                        new IndicatorTemplate("Unit Cost Variance", "\u5355\u4f4d\u6210\u672c\u6ce2\u52a8", "Efficiency", "\u6548\u7387", 0.18, -0.06, 0.04, "%"),
                        new IndicatorTemplate("Inventory Turns", "\u5e93\u5b58\u5468\u8f6c", "Efficiency", "\u6548\u7387", 5.6, 0.5, -0.3, "turns"),
                        new IndicatorTemplate("Delivery Predictability", "\u4ea4\u4ed8\u51c6\u70b9\u7387", "Resilience", "\u97e7\u6027", 0.74, 0.09, -0.05, "%")
                ),
                List.of("supply", "integration", "resilience", "\u53cc\u6e90", "\u7eb5\u5411"),
                new BacktestStats(
                        12,
                        "2019-07 ~ 2020-06", 0.19, 0.22,
                        "2017-01 ~ 2017-12", 0.13, 0.16,
                        "2015-02 ~ 2016-01", -0.05, -0.07,
                        0.61,
                        0.18,
                        0.12,
                        "\u7a33\u624e\u7a33\u6253\uff0c\u9002\u5408\u9632\u5b88\u53cd\u51fb\u8282\u594f\u3002"
                )));

        return Collections.unmodifiableMap(map);
    }

    private static Map<String, String> buildOptionToScenario() {
        Map<String, String> map = new HashMap<>();
        map.put("market_expansion", "EMERGING_MARKET_EXPANSION");
        map.put("market_expansion_full_send", "EMERGING_MARKET_EXPANSION");
        map.put("market_expansion_patrol", "EMERGING_MARKET_EXPANSION");
        map.put("market_expansion_pull_back", "EMERGING_MARKET_EXPANSION");
        map.put("reckless_publicity", "EMERGING_MARKET_EXPANSION");
        map.put("cost_reset", "EFFICIENCY_RESET");
        map.put("cost_reset_hardcore", "EFFICIENCY_RESET");
        map.put("cost_reset_tooling", "EFFICIENCY_RESET");
        map.put("cost_reset_morale_hit", "EFFICIENCY_RESET");
        map.put("ecosystem_partnership", "TECH_ECOSYSTEM_PARTNERSHIP");
        map.put("ecosystem_partnership_flagship", "TECH_ECOSYSTEM_PARTNERSHIP");
        map.put("ecosystem_partnership_data_dive", "TECH_ECOSYSTEM_PARTNERSHIP");
        map.put("ecosystem_partnership_deal_with_devils", "TECH_ECOSYSTEM_PARTNERSHIP");
        map.put("supply_chain_integration", "SUPPLY_CHAIN_RESILIENCE");
        map.put("supply_chain_integration_vertical", "SUPPLY_CHAIN_RESILIENCE");
        map.put("supply_chain_integration_dual_source", "SUPPLY_CHAIN_RESILIENCE");
        map.put("supply_chain_integration_cut_corners", "SUPPLY_CHAIN_RESILIENCE");
        return Collections.unmodifiableMap(map);
    }

    private double round(double value) {
        return Math.round(value * 1000.0) / 1000.0;
    }

    public record ScenarioMatchResult(ScenarioDefinition definition, List<String> matchedSignals) {
        public String scenarioKey() {
            return definition.key();
        }

        public String scenarioName() {
            return definition.displayName();
        }

        public String scenarioNarrative() {
            return definition.narrative();
        }
    }

    private record ScenarioDefinition(String key,
                                      String displayName,
                                      String narrative,
                                      List<IndicatorTemplate> indicators,
                                      List<String> keywords,
                                      BacktestStats backtest) {
    }

    private record IndicatorTemplate(String name,
                                     String displayName,
                                     String mood,
                                     String moodDisplay,
                                     double baseline,
                                     double positiveShift,
                                     double negativeShift,
                                     String units) {
    }

    private record BacktestStats(int windowMonths,
                                 String bestLabel,
                                 double bestReturn,
                                 double bestAnnual,
                                 String medianLabel,
                                 double medianReturn,
                                 double medianAnnual,
                                 String worstLabel,
                                 double worstReturn,
                                 double worstAnnual,
                                 double hitRate,
                                 double volatility,
                                 double drawdown,
                                 String confidence) {
    }
}
