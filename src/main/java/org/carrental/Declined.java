package org.carrental;

public record Declined (DeclineReason reason) implements Payment {
    
}
