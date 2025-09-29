package com.jasperRigters.tradingBot.bitvavo.DTO;

import java.util.List;

public class BitvavoIncomingOrderDTO {
    private String orderId;
    private String clientOrderId;
    private String market;
    private long created;
    private long updated;
    private String status;
    private String side;
    private String orderType;
    private String amount;
    private String amountRemaining;
    private String price;
    private String amountQuote;
    private String amountQuoteRemaining;
    private String onHold;
    private String onHoldCurrency;
    private String triggerPrice;
    private String triggerAmount;
    private String triggerType;
    private String triggerReference;
    private String filledAmount;
    private String filledAmountQuote;
    private String feePaid;
    private List<Object> fills;

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public String getClientOrderId() {
        return clientOrderId;
    }

    public void setClientOrderId(String clientOrderId) {
        this.clientOrderId = clientOrderId;
    }

    public String getMarket() {
        return market;
    }

    public void setMarket(String market) {
        this.market = market;
    }

    public long getCreated() {
        return created;
    }

    public void setCreated(long created) {
        this.created = created;
    }

    public long getUpdated() {
        return updated;
    }

    public void setUpdated(long updated) {
        this.updated = updated;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getSide() {
        return side;
    }

    public void setSide(String side) {
        this.side = side;
    }

    public String getOrderType() {
        return orderType;
    }

    public void setOrderType(String orderType) {
        this.orderType = orderType;
    }

    public String getAmount() {
        return amount;
    }

    public void setAmount(String amount) {
        this.amount = amount;
    }

    public String getAmountRemaining() {
        return amountRemaining;
    }

    public void setAmountRemaining(String amountRemaining) {
        this.amountRemaining = amountRemaining;
    }

    public String getPrice() {
        return price;
    }

    public void setPrice(String price) {
        this.price = price;
    }

    public String getAmountQuote() {
        return amountQuote;
    }

    public void setAmountQuote(String amountQuote) {
        this.amountQuote = amountQuote;
    }

    public String getAmountQuoteRemaining() {
        return amountQuoteRemaining;
    }

    public void setAmountQuoteRemaining(String amountQuoteRemaining) {
        this.amountQuoteRemaining = amountQuoteRemaining;
    }

    public String getOnHold() {
        return onHold;
    }

    public void setOnHold(String onHold) {
        this.onHold = onHold;
    }

    public String getOnHoldCurrency() {
        return onHoldCurrency;
    }

    public void setOnHoldCurrency(String onHoldCurrency) {
        this.onHoldCurrency = onHoldCurrency;
    }

    public String getTriggerPrice() {
        return triggerPrice;
    }

    public void setTriggerPrice(String triggerPrice) {
        this.triggerPrice = triggerPrice;
    }

    public String getTriggerAmount() {
        return triggerAmount;
    }

    public void setTriggerAmount(String triggerAmount) {
        this.triggerAmount = triggerAmount;
    }

    public String getTriggerType() {
        return triggerType;
    }

    public void setTriggerType(String triggerType) {
        this.triggerType = triggerType;
    }

    public String getTriggerReference() {
        return triggerReference;
    }

    public void setTriggerReference(String triggerReference) {
        this.triggerReference = triggerReference;
    }

    public String getFilledAmount() {
        return filledAmount;
    }

    public void setFilledAmount(String filledAmount) {
        this.filledAmount = filledAmount;
    }

    public String getFilledAmountQuote() {
        return filledAmountQuote;
    }

    public void setFilledAmountQuote(String filledAmountQuote) {
        this.filledAmountQuote = filledAmountQuote;
    }

    public String getFeePaid() {
        return feePaid;
    }

    public void setFeePaid(String feePaid) {
        this.feePaid = feePaid;
    }

    public List<Object> getFills() {
        return fills;
    }

    public void setFills(List<Object> fills) {
        this.fills = fills;
    }
}
