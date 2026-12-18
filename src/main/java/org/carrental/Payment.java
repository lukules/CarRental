package org.carrental;

sealed interface Payment permits Paid, Declined {
    
}
