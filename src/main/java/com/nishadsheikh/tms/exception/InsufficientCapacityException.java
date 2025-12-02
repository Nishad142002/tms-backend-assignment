package com.nishadsheikh.tms.exception;

public class InsufficientCapacityException extends RuntimeException{
    public InsufficientCapacityException(String message){
        super(message);
    }
}
