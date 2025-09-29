package com.jasperRigters.tradingBot.bitvavo;

import com.jasperRigters.tradingBot.bitvavo.DTO.BitvavoTickDTO;

import java.util.concurrent.*;

public class BitvavoTickQueHandler {
    private final ConcurrentHashMap<String, BlockingQueue<BitvavoTickDTO>> marketQueues;
    private final ExecutorService marketThreadPool;
    private final BitvavoTickerHandler bitvavoTickerHandler;

    public BitvavoTickQueHandler(BitvavoTickerHandler bitvavoTickerHandler) {
        this.marketThreadPool = Executors.newWorkStealingPool();
        this.bitvavoTickerHandler = bitvavoTickerHandler;
        this.marketQueues = new ConcurrentHashMap<>();
    }

    public void handleTick(BitvavoTickDTO tick) {
        marketQueues.computeIfAbsent(tick.getMarket(), k -> new LinkedBlockingQueue<>()).add(tick);
        marketThreadPool.execute(() -> processMarketQueue(tick.getMarket()));
    }

    private void processMarketQueue(String market) {
        BlockingQueue<BitvavoTickDTO> queue = marketQueues.get(market);
        while (true) {
            try {
                BitvavoTickDTO tick = queue.take(); // Blocks until an element is available
                bitvavoTickerHandler.processTick(tick);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }
}
