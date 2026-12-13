package org.example;

/**
 * Игрок. Соответствует таблице player.
 * Команда и позиция хранятся как объекты (в БД это внешние ключи).
 */
public class Player {
    private int id;
    private String name;
    private Team team;
    private Position position;
    private int heightIn;      // рост в дюймах
    private int weightLbs;     // вес в фунтах
    private double age;        // возраст в годах

    public Player() {
    }

    public Player(String name, Team team, Position position,
                  int heightIn, int weightLbs, double age) {
        this.name = name;
        this.team = team;
        this.position = position;
        this.heightIn = heightIn;
        this.weightLbs = weightLbs;
        this.age = age;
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

    public Team getTeam() {
        return team;
    }

    public void setTeam(Team team) {
        this.team = team;
    }

    public Position getPosition() {
        return position;
    }

    public void setPosition(Position position) {
        this.position = position;
    }

    public int getHeightIn() {
        return heightIn;
    }

    public void setHeightIn(int heightIn) {
        this.heightIn = heightIn;
    }

    public int getWeightLbs() {
        return weightLbs;
    }

    public void setWeightLbs(int weightLbs) {
        this.weightLbs = weightLbs;
    }

    public double getAge() {
        return age;
    }

    public void setAge(double age) {
        this.age = age;
    }

    public String toString() {
        return "Player{name='" + name + "', team=" + (team != null ? team.getCode() : null)
                + ", position=" + (position != null ? position.getName() : null)
                + ", heightIn=" + heightIn + ", weightLbs=" + weightLbs
                + ", age=" + age + "}";
    }
}