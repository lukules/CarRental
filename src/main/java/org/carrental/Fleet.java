package org.carrental;

import java.util.Map;
import java.util.Objects;

public final class Fleet {
    private final Map<CarType, Integer> capacity;

    public Fleet(Map<CarType, Integer> capacity) {
        Objects.requireNonNull(capacity, "Capacity must not be null");

        for(Map.Entry<CarType, Integer> entry : capacity.entrySet()) {
            CarType type = entry.getKey();
            Integer count = entry.getValue();

            Objects.requireNonNull(type, "Type must not be null");
            Objects.requireNonNull(count, "Count must not be null");

            if (count < 0) {
                throw new IllegalArgumentException("Count for " + type + " must not be negative");
            }
        }

        this.capacity = Map.copyOf(capacity);
    }


    public int capacityOf(CarType type) {
        Integer count = capacity.get(type);

        if(count == null) return 0;

        return count;
    }

}
