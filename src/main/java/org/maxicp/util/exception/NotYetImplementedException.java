/*
 * MaxiCP is under MIT License
 * Copyright (c) 2023-2026 UCLouvain
 * Authors: Pierre Schaus, Guillaume Derval, Augustin Delecluse, Laurent Michel, Pascal Van Hentenryck
 */

package org.maxicp.util.exception;


public class NotYetImplementedException extends UnsupportedOperationException {
    public NotYetImplementedException(String message) {
        super(message);
    }

    public NotYetImplementedException() {
        super();
    }

    public void print() {
        System.err.println(this + " " + (getStackTrace()[0].toString()));
        //printStackTrace();
    }


}
