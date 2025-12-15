CREATE TABLE IF NOT EXISTS CAT (
    ID INT AUTO_INCREMENT PRIMARY KEY,
    NAME VARCHAR(256),
    AGE INT,
    COLOR VARCHAR(256)
);

INSERT INTO CAT (NAME, AGE, COLOR) VALUES
('Барсик', 2, 'Рыжий'),
('Петя', 7, 'Черный'),
('Чепуха', 4, 'Белый');