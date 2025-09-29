package com.jasperRigters.tradingBot.bitvavo.DTO;

public class BitvavoOutgoingOrderDTO {
    private String market;
    private String side;
    private String amount;
    private String price;
    private String clientOrderId;
    private final String orderType = "limit"; // Default value
    private final String timeInForce = "GTC"; // Default value
    private final boolean postOnly = false; // Default value
    private final String selfTradePrevention = "decrementAndCancel"; // Default value
    private final boolean responseRequired = true; // Default value

    public String getMarket() {
        return market;
    }

    public void setMarket(String market) {
        this.market = market;
    }

    public String getSide() {
        return side;
    }

    public void setSide(String side) {
        this.side = side;
    }

    public String getAmount() {
        return amount;
    }

    public void setAmount(String amount) {
        this.amount = amount;
    }

    public String getPrice() {
        return price;
    }

    public void setPrice(String price) {
        this.price = price;
    }

    public String getClientOrderId() {
        return clientOrderId;
    }

    public void setClientOrderId(String clientOrderId) {
        this.clientOrderId = clientOrderId;
    }

    public String getOrderType() {
        return orderType;
    }

    public String getTimeInForce() {
        return timeInForce;
    }

    public boolean isPostOnly() {
        return postOnly;
    }

    public String getSelfTradePrevention() {
        return selfTradePrevention;
    }

    public boolean isResponseRequired() {
        return responseRequired;
    }


}
