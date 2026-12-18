package org.carrental;

sealed interface Payment {
    record Paid (String transactionId) implements Payment {
    
    }
     record Declined (DeclineReason reason) implements Payment {
        
    }


    
}
