package com.axiangyh.checkrep.demo;

import org.junit.jupiter.api.Test;

public class BoundedCounterTest {

    @Test
    public void testAll() {
        BoundedCounter boundedCounter = new BoundedCounter(2);
        boundedCounter.increment();
        boundedCounter.increment();
        boundedCounter.increment();
    }
}
