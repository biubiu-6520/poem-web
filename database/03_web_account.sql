CREATE USER IF NOT EXISTS 'poem_web'@'localhost' IDENTIFIED BY 'ChangeMe_2026!';
GRANT SELECT, INSERT, UPDATE, DELETE ON poem_db.* TO 'poem_web'@'localhost';
GRANT EXECUTE ON poem_db.* TO 'poem_web'@'localhost';
