package org.example;

/**
 * Команда. Соответствует таблице team.
 */
public class Team {
    private int id;        // id в базе (заполняется после вставки)
    private String code;   // код команды, например "BAL"

    public Team() {
    }

    public Team(String code) {
        this.code = code;
    }

    public Team(int id, String code) {
        this.id = id;
        this.code = code;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String toString() {
        return "Team{id=" + id + ", code='" + code + "'}";
    }
}