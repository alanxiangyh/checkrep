package com.axiangyh.checkrep.demo;

import com.axiangyh.checkrep.annotation.CheckRep;

@CheckRep
public class BoundedCounter {

    private int count;
    private final int limit;
    // RI: 0 <= count <= limit

    /**
     * @requires limit >= 0
     */
    public BoundedCounter(int limit) {
        this.count = 0;
        this.limit = limit;
    }

    private void checkRep() {
        if (count < 0 || count > limit) {
            throw new IllegalStateException("count " + count + " not in [0, " + limit + "]");
        }
    }

    /**
     * @return true if the count was incremented, false if it was already at the limit
     * @modifies this
     * @effects increments the count if it is below the limit
     */
    public boolean increment() {
        if (count < limit) {
            count++;
            return true;
        } else {
            return false;
        }
    }
}