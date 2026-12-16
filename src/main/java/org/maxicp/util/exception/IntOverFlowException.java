/*
 * MaxiCP is under MIT License
 * Copyright (c) 2023-2026 UCLouvain
 * Authors: Pierre Schaus, Guillaume Derval, Augustin Delecluse, Laurent Michel, Pascal Van Hentenryck
 */

package org.maxicp.util.exception;


public class IntOverFlowException extends RuntimeException {

    public IntOverFlowException(String message) {
        super(message);
    }

    public String toString() {
        return "possible overflow on integer "+ super.toString();
    }


}
