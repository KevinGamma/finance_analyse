package com.finance_analysis.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.finance_analysis.dto.IntradayCandle;
import com.finance_analysis.dto.IntradayTimeSeriesResponse;
import com.finance_analysis.dto.PaperAccountView;
import com.finance_analysis.dto.PaperOrderRequest;
import com.finance_analysis.dto.PaperOrderView;
import com.finance_analysis.dto.PaperPositionView;
import com.finance_analysis.dto.PaperTradingSummary;
import com.finance_analysis.exception.TradingException;
import com.finance_analysis.mapper.PaperOrderMapper;
import com.finance_analysis.mapper.PaperPositionMapper;
import com.finance_analysis.mapper.PaperTradeAccountMapper;
import com.finance_analysis.model.PaperOrder;
import com.finance_analysis.model.PaperOrderSide;
import com.finance_analysis.model.PaperPosition;
import com.finance_analysis.model.PaperTradeAccount;

@Service
public class PaperTradingService {

    private static final Logger log = LoggerFactory.getLogger(PaperTradingService.class);

    private static final BigDecimal INITIAL_CASH = new BigDecimal("1000000.00");
    private static final BigDecimal ZERO = BigDecimal.ZERO.setScale(4, RoundingMode.HALF_UP);
    private static final String DEFAULT_INTERVAL = "5min";
    private static final int RECENT_ORDER_LIMIT = 20;

    private final PaperTradeAccountMapper accountMapper;
    private final PaperPositionMapper positionMapper;
    private final PaperOrderMapper orderMapper;
    private final IntradayMarketDataService intradayMarketDataService;

    public PaperTradingService(PaperTradeAccountMapper accountMapper,
                               PaperPositionMapper positionMapper,
                               PaperOrderMapper orderMapper,
                               IntradayMarketDataService intradayMarketDataService) {
        this.accountMapper = accountMapper;
        this.positionMapper = positionMapper;
        this.orderMapper = orderMapper;
        this.intradayMarketDataService = intradayMarketDataService;
    }

    public PaperTradingSummary getSummary(Long userId, String interval) {
        return buildSummary(userId, resolveInterval(interval));
    }

    @Transactional
    public PaperTradingSummary placeOrder(Long userId, PaperOrderRequest request) {
        String symbol = normalizeSymbol(request.getSymbol());
        PaperOrderSide side = PaperOrderSide.fromString(request.getSide());
        if (request.getQuantity() <= 0) {
            throw new TradingException("交易数量必须为正数");
        }
        long quantity = request.getQuantity();
        String interval = resolveInterval(request.getInterval());
        BigDecimal price = fetchLatestPrice(symbol, interval);
        if (price == null || price.compareTo(BigDecimal.ZERO) <= 0) {
            throw new TradingException("未能获取该股票的最新价格，请稍后再试");
        }
        price = scale(price);
        BigDecimal quantityDecimal = BigDecimal.valueOf(quantity);
        BigDecimal tradeValue = scale(price.multiply(quantityDecimal));
        LocalDateTime now = LocalDateTime.now();

        PaperTradeAccount account = getOrCreateAccount(userId, now);
        PaperPosition position = positionMapper.findByUserAndSymbol(userId, symbol);

        if (side == PaperOrderSide.BUY) {
            executeBuy(account, position, symbol, quantity, price, tradeValue, now, userId);
        } else {
            executeSell(account, position, symbol, quantity, price, tradeValue, now);
        }

        accountMapper.updateBalances(account.getId(), account.getCashBalance(), account.getRealizedPnl());

        PaperOrder order = new PaperOrder();
        order.setUserId(userId);
        order.setSymbol(symbol);
        order.setSide(side.getValue());
        order.setQuantity(quantity);
        order.setExecutedPrice(price);
        order.setExecutedValue(tradeValue);
        order.setStatus("FILLED");
        order.setExecutedAt(now);
        order.setCreatedAt(now);
        order.setUpdatedAt(now);
        orderMapper.insert(order);

        return buildSummary(userId, interval);
    }

    private void executeBuy(PaperTradeAccount account,
                            PaperPosition position,
                            String symbol,
                            long quantity,
                            BigDecimal price,
                            BigDecimal tradeValue,
                            LocalDateTime now,
                            Long userId) {
        if (account.getCashBalance().compareTo(tradeValue) < 0) {
            throw new TradingException("可用现金不足以完成买入");
        }
        account.setCashBalance(scale(account.getCashBalance().subtract(tradeValue)));

        if (position == null) {
            PaperPosition newPosition = new PaperPosition();
            newPosition.setUserId(userId);
            newPosition.setSymbol(symbol);
            newPosition.setQuantity(quantity);
            newPosition.setAverageCost(price);
            newPosition.setCreatedAt(now);
            newPosition.setUpdatedAt(now);
            positionMapper.insert(newPosition);
        } else {
            BigDecimal existingQty = BigDecimal.valueOf(position.getQuantity());
            BigDecimal newQty = existingQty.add(BigDecimal.valueOf(quantity));
            BigDecimal existingCost = position.getAverageCost().multiply(existingQty);
            BigDecimal totalCost = existingCost.add(tradeValue);
            BigDecimal newAverage = scale(totalCost.divide(newQty, 4, RoundingMode.HALF_UP));

            position.setQuantity(position.getQuantity() + quantity);
            position.setAverageCost(newAverage);
            position.setUpdatedAt(now);
            positionMapper.update(position);
        }
    }

    private void executeSell(PaperTradeAccount account,
                             PaperPosition position,
                             String symbol,
                             long quantity,
                             BigDecimal price,
                             BigDecimal tradeValue,
                             LocalDateTime now) {
        if (position == null || position.getQuantity() < quantity) {
            throw new TradingException("持仓数量不足，无法卖出");
        }
        BigDecimal quantityDecimal = BigDecimal.valueOf(quantity);
        BigDecimal proceeds = tradeValue;
        BigDecimal costBasis = scale(position.getAverageCost().multiply(quantityDecimal));
        BigDecimal realized = scale(proceeds.subtract(costBasis));

        account.setCashBalance(scale(account.getCashBalance().add(proceeds)));
        account.setRealizedPnl(scale(account.getRealizedPnl().add(realized)));

        long remaining = position.getQuantity() - quantity;
        if (remaining <= 0) {
            positionMapper.delete(position.getId());
        } else {
            position.setQuantity(remaining);
            position.setUpdatedAt(now);
            // 卖出后平均成本保持不变
            positionMapper.update(position);
        }
    }

    private PaperTradingSummary buildSummary(Long userId, String interval) {
        LocalDateTime now = LocalDateTime.now();
        PaperTradeAccount account = getOrCreateAccount(userId, now);
        List<PaperPosition> positions = positionMapper.findByUser(userId);
        List<PaperPositionView> positionViews = new ArrayList<>();
        BigDecimal totalMarketValue = ZERO;
        BigDecimal totalUnrealized = ZERO;

        for (PaperPosition position : positions) {
            PaperPositionView view = new PaperPositionView();
            view.setSymbol(position.getSymbol());
            view.setQuantity(position.getQuantity());
            view.setAverageCost(scale(position.getAverageCost()));

            try {
                BigDecimal marketPrice = fetchLatestPrice(position.getSymbol(), interval);
                if (marketPrice != null && marketPrice.compareTo(BigDecimal.ZERO) > 0) {
                    marketPrice = scale(marketPrice);
                    BigDecimal quantityDecimal = BigDecimal.valueOf(position.getQuantity());
                    BigDecimal marketValue = scale(marketPrice.multiply(quantityDecimal));
                    BigDecimal costBasis = scale(position.getAverageCost().multiply(quantityDecimal));
                    BigDecimal unrealized = scale(marketValue.subtract(costBasis));

                    view.setMarketPrice(marketPrice);
                    view.setMarketValue(marketValue);
                    view.setUnrealizedPnl(unrealized);
                    totalMarketValue = scale(totalMarketValue.add(marketValue));
                    totalUnrealized = scale(totalUnrealized.add(unrealized));
                } else {
                    view.setMarketPrice(null);
                    view.setMarketValue(null);
                    view.setUnrealizedPnl(null);
                }
            } catch (TradingException ex) {
                log.warn("Failed to refresh latest price for {}: {}", position.getSymbol(), ex.getMessage());
                view.setMarketPrice(null);
                view.setMarketValue(null);
                view.setUnrealizedPnl(null);
            }

            positionViews.add(view);
        }

        PaperAccountView accountView = new PaperAccountView();
        BigDecimal cashBalance = scale(account.getCashBalance());
        BigDecimal realizedPnl = scale(account.getRealizedPnl());
        BigDecimal cumulativePnl = scale(realizedPnl.add(totalUnrealized));

        accountView.setCashBalance(cashBalance);
        accountView.setRealizedPnl(realizedPnl);
        accountView.setTotalMarketValue(totalMarketValue);
        accountView.setTotalEquity(scale(cashBalance.add(totalMarketValue)));
        accountView.setCumulativePnl(cumulativePnl);

        List<PaperOrder> recentOrders = orderMapper.findRecentByUser(userId, RECENT_ORDER_LIMIT);
        List<PaperOrderView> orderViews = new ArrayList<>();
        for (PaperOrder order : recentOrders) {
            PaperOrderView view = new PaperOrderView();
            view.setId(order.getId());
            view.setSymbol(order.getSymbol());
            view.setSide(order.getSide());
            view.setQuantity(order.getQuantity());
            view.setExecutedPrice(scale(order.getExecutedPrice()));
            view.setExecutedValue(scale(order.getExecutedValue()));
            view.setStatus(order.getStatus());
            view.setExecutedAt(order.getExecutedAt());
            orderViews.add(view);
        }

        PaperTradingSummary summary = new PaperTradingSummary();
        summary.setAccount(accountView);
        summary.setPositions(positionViews);
        summary.setRecentOrders(orderViews);
        summary.setGeneratedAt(now);
        return summary;
    }

    private PaperTradeAccount getOrCreateAccount(Long userId, LocalDateTime now) {
        PaperTradeAccount account = accountMapper.findByUserId(userId);
        if (account == null) {
            account = new PaperTradeAccount();
            account.setUserId(userId);
            account.setCashBalance(scale(INITIAL_CASH));
            account.setRealizedPnl(scale(BigDecimal.ZERO));
            account.setCreatedAt(now);
            account.setUpdatedAt(now);
            accountMapper.insert(account);
        } else {
            account.setCashBalance(scale(account.getCashBalance()));
            account.setRealizedPnl(scale(account.getRealizedPnl()));
        }
        return account;
    }

    private BigDecimal fetchLatestPrice(String symbol, String interval) {
        try {
            IntradayTimeSeriesResponse response = intradayMarketDataService.fetchIntradaySeries(symbol, interval);
            List<IntradayCandle> candles = response.getCandles();
            if (candles == null || candles.isEmpty()) {
                throw new TradingException("暂无最新行情数据");
            }
            IntradayCandle latest = candles.get(candles.size() - 1);
            if (latest.getClose() == null) {
                throw new TradingException("缺少最新收盘价");
            }
            return latest.getClose();
        } catch (TradingException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new TradingException("获取行情失败", ex);
        }
    }

    private String resolveInterval(String interval) {
        if (interval == null || interval.isBlank()) {
            return DEFAULT_INTERVAL;
        }
        String normalized = interval.trim().toLowerCase(Locale.ENGLISH);
        switch (normalized) {
            case "1min":
            case "5min":
            case "15min":
            case "30min":
            case "60min":
                return normalized;
            default:
                return DEFAULT_INTERVAL;
        }
    }

    private String normalizeSymbol(String symbol) {
        if (symbol == null) {
            throw new TradingException("股票代码不能为空");
        }
        String normalized = symbol.trim().toUpperCase(Locale.ENGLISH);
        if (normalized.isEmpty()) {
            throw new TradingException("股票代码不能为空");
        }
        return normalized;
    }

    private BigDecimal scale(BigDecimal value) {
        if (value == null) {
            return ZERO;
        }
        return value.setScale(4, RoundingMode.HALF_UP);
    }
}
