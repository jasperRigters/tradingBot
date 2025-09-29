package com.jasperRigters.tradingBot.bitvavo;

import com.jasperRigters.tradingBot.bitvavo.DTO.BitvavoTickDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;
import org.mockito.Mockito;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.any;

public class BitvavoTickQueHandlerTest {

    private BitvavoTickerHandler mockBitvavoTickerHandler;
    private BitvavoTickQueHandler bitvavoTickQueHandler;

    @BeforeEach
    void setUp() {
        mockBitvavoTickerHandler = Mockito.mock(BitvavoTickerHandler.class);
        bitvavoTickQueHandler = new BitvavoTickQueHandler(mockBitvavoTickerHandler);
    }

    @Test
    void testSequentialProcessingForSameMarket() throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(1); // We only wait for one to ensure processing starts

        // Mock the processTick to introduce a delay for the first tick
        AtomicInteger tickCount = new AtomicInteger(0);
        Mockito.doAnswer(invocation -> {
            if (tickCount.getAndIncrement() == 0) { // For the first tick only
                // Introduce a half-second delay to simulate processing time
                Thread.sleep(500);
            }
            latch.countDown(); // Count down on processing of the first tick
            return null;
        }).when(mockBitvavoTickerHandler).processTick(any(BitvavoTickDTO.class));

        BitvavoTickDTO tick1 = new BitvavoTickDTO();
        tick1.setMarket("TEST-EUR");
        tick1.setBestAsk("1000");
        BitvavoTickDTO tick2 = new BitvavoTickDTO();
        tick2.setMarket("TEST-EUR");
        tick2.setBestAsk("1001");

        bitvavoTickQueHandler.handleTick(tick1); // This will be processed with a delay
        bitvavoTickQueHandler.handleTick(tick2); // This should queue up immediately after

        // Wait for the first tick to start processing, but don't necessarily wait for both to finish
        boolean completed = latch.await(3000, TimeUnit.MILLISECONDS);
        assertTrue(completed, "First tick was not processed in time");

        // Additional delay to ensure second tick gets processed if necessary
        // This should be longer than any expected processing delay to ensure the test environment is robust
        Thread.sleep(8000); // Adjust based on actual processing times observed
        // Verify the order of processing
        InOrder inOrder = Mockito.inOrder(mockBitvavoTickerHandler);
        inOrder.verify(mockBitvavoTickerHandler).processTick(tick1);
        inOrder.verify(mockBitvavoTickerHandler).processTick(tick2);
    }
}
