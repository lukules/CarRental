package org.carrental;
import java.util.Objects;

sealed interface Payment {
    record Paid (String transactionId) implements Payment {
        public Paid {
            Objects.requireNonNull(transactionId, "TransactionID must not be null");
        }
    
    }

     record Declined (DeclineReason reason) implements Payment {
        public Declined {
            Objects.requireNonNull(reason, "Reason must not be null");
        }
        
    }
    
}
