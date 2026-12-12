package org.misis.tp.lab3.core;

public class InsufficientGoldException extends IllegalStateException {

    public InsufficientGoldException(int required, int available) {
        super(String.format("Не хватает золота: нужно %d, есть %d", required, available));
    }

}
