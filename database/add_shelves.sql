-- Run once on a database imported before shelves were added. (The program also creates this table by itself.)
USE pharmastock;
-- Shelves of the shelf map. Each shelf is named rack letter + number (A1, A2, B3 ...).
-- Use the "Add shelf" button on the Shelf map screen to add more.
CREATE TABLE IF NOT EXISTS shelves (
    rack   CHAR(1) NOT NULL,
    number TINYINT NOT NULL,
    PRIMARY KEY (rack, number)
);
INSERT IGNORE INTO shelves (rack, number) VALUES
    ('A',1),('A',2),('A',3),('A',4),('B',1),('B',2),('B',3),('B',4),
    ('C',1),('C',2),('C',3),('C',4),('D',1),('D',2),('D',3),('D',4);
