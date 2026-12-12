package org.misis.tp.lab6.error;

public class InventoryIndexException extends RuntimeException {

    public InventoryIndexException() {
        super("В инвентаре нет предмета с таким индексом");
    }

}
