package org.example;

/**
 * Позиция игрока. Соответствует таблице position.
 */
public class Position {
    private int id;        // id в базе (заполняется после вставки)
    private String name;   // название позиции, например "Catcher"

    public Position() {
    }

    public Position(String name) {
        this.name = name;
    }

    public Position(int id, String name) {
        this.id = id;
        this.name = name;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String toString() {
        return "Position{id=" + id + ", name='" + name + "'}";
    }
}