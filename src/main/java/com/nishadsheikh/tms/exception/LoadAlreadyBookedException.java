package com.nishadsheikh.tms.exception;

public class LoadAlreadyBookedException extends RuntimeException{
    public LoadAlreadyBookedException(String message){
        super(message);
    }
}
