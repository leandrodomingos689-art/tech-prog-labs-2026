package org.misis.tp.lab3.core;

public class HeroNotFoundException extends IllegalArgumentException {

    public HeroNotFoundException(String name) {
        super("Герой с именем " + name + " не существует");
    }

}
