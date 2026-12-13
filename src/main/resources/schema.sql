PRAGMA foreign_keys = ON;

CREATE TABLE IF NOT EXISTS team (
                                    id   INTEGER PRIMARY KEY AUTOINCREMENT,
                                    code TEXT NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS position (
                                        id   INTEGER PRIMARY KEY AUTOINCREMENT,
                                        name TEXT NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS player (
                                      id          INTEGER PRIMARY KEY AUTOINCREMENT,
                                      name        TEXT    NOT NULL,
                                      team_id     INTEGER NOT NULL,
                                      position_id INTEGER NOT NULL,
                                      height_in   INTEGER NOT NULL,
                                      weight_lbs  INTEGER NOT NULL,
                                      age         REAL    NOT NULL,
                                      FOREIGN KEY (team_id)     REFERENCES team(id),
    FOREIGN KEY (position_id) REFERENCES position(id)
    );