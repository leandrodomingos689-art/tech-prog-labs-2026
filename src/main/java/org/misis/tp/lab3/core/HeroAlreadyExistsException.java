package org.misis.tp.lab3.core;

public class HeroAlreadyExistsException extends IllegalArgumentException {

    public HeroAlreadyExistsException(String name) {
        super("Герой с именем " + name + " уже существует");
    }

}
