-- 新库初始化；已有 poem_db 请先备份，不要直接覆盖。
CREATE DATABASE IF NOT EXISTS poem_db CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;

USE poem_db;

CREATE TABLE dynasty (
    dynasty_id INT AUTO_INCREMENT PRIMARY KEY,
    dynasty_name VARCHAR(30) NOT NULL UNIQUE,
    start_year SMALLINT,
    end_year SMALLINT,
    intro VARCHAR(1000),
    CHECK(start_year <= end_year)
);

CREATE TABLE genre (
    genre_id INT AUTO_INCREMENT PRIMARY KEY,
    genre_name VARCHAR(30) NOT NULL UNIQUE,
    category VARCHAR(30),
    description VARCHAR(1000)
);

CREATE TABLE theme (
    theme_id INT AUTO_INCREMENT PRIMARY KEY,
    theme_name VARCHAR(20) NOT NULL UNIQUE,
    description VARCHAR(1000)
);

CREATE TABLE sys_role (
    role_id INT AUTO_INCREMENT PRIMARY KEY,
    role_name VARCHAR(30) NOT NULL UNIQUE,
    description VARCHAR(200)
);

CREATE TABLE poet (
    poet_id INT AUTO_INCREMENT PRIMARY KEY,
    poet_name VARCHAR(30) NOT NULL,
    dynasty_id INT NOT NULL,
    courtesy_name VARCHAR(30),
    pseudonym VARCHAR(30),
    gender ENUM('男', '女', '未知') NOT NULL DEFAULT '男',
    birth_year SMALLINT,
    death_year SMALLINT,
    hometown VARCHAR(50),
    intro VARCHAR(1000),
    poem_count INT NOT NULL DEFAULT 0,
    UNIQUE(poet_name, dynasty_id),
    FOREIGN KEY(dynasty_id) REFERENCES dynasty(dynasty_id),
    CHECK(birth_year <= death_year),
    CHECK(poem_count >= 0)
);

CREATE TABLE poem (
    poem_id INT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(80) NOT NULL,
    poet_id INT NOT NULL,
    dynasty_id INT NOT NULL,
    genre_id INT NOT NULL,
    content TEXT NOT NULL,
    word_count INT NOT NULL DEFAULT 0,
    famous_line VARCHAR(200),
    background VARCHAR(1000),
    appreciation TEXT,
    status ENUM('草稿', '已发布', '已下架') NOT NULL DEFAULT '草稿',
    view_count INT NOT NULL DEFAULT 0,
    comment_count INT NOT NULL DEFAULT 0,
    avg_score DECIMAL(3, 2) NOT NULL DEFAULT 0,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(title, poet_id),
    FOREIGN KEY(poet_id) REFERENCES poet(poet_id) ON DELETE CASCADE,
    FOREIGN KEY(dynasty_id) REFERENCES dynasty(dynasty_id),
    FOREIGN KEY(genre_id) REFERENCES genre(genre_id),
    CHECK(CHAR_LENGTH(content) >= 4),
    CHECK(word_count >= 0 AND view_count >= 0 AND comment_count >= 0),
    CHECK(avg_score BETWEEN 0 AND 5)
);

CREATE TABLE poem_theme (
    poem_id INT,
    theme_id INT,
    PRIMARY KEY(poem_id, theme_id),
    FOREIGN KEY(poem_id) REFERENCES poem(poem_id) ON DELETE CASCADE,
    FOREIGN KEY(theme_id) REFERENCES theme(theme_id) ON DELETE CASCADE
);

CREATE TABLE anthology (
    anthology_id INT AUTO_INCREMENT PRIMARY KEY,
    anthology_name VARCHAR(80) NOT NULL UNIQUE,
    compiler VARCHAR(50),
    dynasty_id INT,
    compile_year SMALLINT,
    intro VARCHAR(1000),
    FOREIGN KEY(dynasty_id) REFERENCES dynasty(dynasty_id)
);

CREATE TABLE anthology_poem (
    anthology_id INT,
    poem_id INT,
    page_no INT,
    PRIMARY KEY(anthology_id, poem_id),
    FOREIGN KEY(anthology_id) REFERENCES anthology(anthology_id) ON DELETE CASCADE,
    FOREIGN KEY(poem_id) REFERENCES poem(poem_id) ON DELETE CASCADE,
    CHECK(page_no > 0)
);

CREATE TABLE app_user (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(30) NOT NULL UNIQUE,
    password_hash VARCHAR(100) NOT NULL,
    nickname VARCHAR(30),
    email VARCHAR(60) UNIQUE,
    role_id INT NOT NULL,
    reg_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    last_login DATETIME,
    status ENUM('正常', '禁用') NOT NULL DEFAULT '正常',
    FOREIGN KEY(role_id) REFERENCES sys_role(role_id),
    CHECK(CHAR_LENGTH(password_hash) >= 8),
    CHECK(email LIKE '%@%.%')
);

CREATE TABLE favorite (
    fav_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    poem_id INT NOT NULL,
    fav_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    note VARCHAR(200),
    UNIQUE(user_id, poem_id),
    FOREIGN KEY(user_id) REFERENCES app_user(user_id),
    FOREIGN KEY(poem_id) REFERENCES poem(poem_id) ON DELETE CASCADE
);

CREATE TABLE `comment` (
    comment_id INT AUTO_INCREMENT PRIMARY KEY,
    poem_id INT NOT NULL,
    user_id INT NOT NULL,
    content VARCHAR(500) NOT NULL,
    score TINYINT NOT NULL DEFAULT 5,
    comment_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    status ENUM('待审核', '通过', '屏蔽') NOT NULL DEFAULT '待审核',
    FOREIGN KEY(poem_id) REFERENCES poem(poem_id) ON DELETE CASCADE,
    FOREIGN KEY(user_id) REFERENCES app_user(user_id),
    CHECK(CHAR_LENGTH(TRIM(content)) BETWEEN 1 AND 500),
    CHECK(score BETWEEN 1 AND 5)
);

CREATE TABLE read_log (
    log_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    poem_id INT NOT NULL,
    user_id INT,
    read_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    ip_address VARCHAR(45),
    FOREIGN KEY(poem_id) REFERENCES poem(poem_id) ON DELETE CASCADE,
    FOREIGN KEY(user_id) REFERENCES app_user(user_id) ON DELETE SET NULL
);

CREATE INDEX idx_poem_title ON poem(title);
CREATE INDEX idx_poem_poet ON poem(poet_id);
CREATE INDEX idx_poem_dynasty ON poem(dynasty_id);
CREATE INDEX idx_poem_genre ON poem(genre_id);
CREATE INDEX idx_poem_status ON poem(status);
CREATE INDEX idx_poem_views ON poem(view_count DESC);
CREATE INDEX idx_poet_name ON poet(poet_name);
CREATE INDEX idx_comment_poem ON `comment`(poem_id, comment_time);
CREATE INDEX idx_fav_user ON favorite(user_id, fav_time);
CREATE INDEX idx_log_time ON read_log(read_time);

CREATE VIEW v_poem_detail AS
    SELECT p.*, o.poet_name, d.dynasty_name, g.genre_name
    FROM poem p
    JOIN poet o USING(poet_id)
    JOIN dynasty d ON d.dynasty_id = p.dynasty_id
    JOIN genre g USING(genre_id);

CREATE VIEW v_poet_stat AS
    SELECT
        o.poet_id,
        o.poet_name,
        d.dynasty_name,
        o.gender,
        o.poem_count,
        COUNT(p.poem_id) published_cnt,
        COALESCE(AVG(NULLIF(p.avg_score, 0)), 0) avg_score,
        COALESCE(SUM(p.view_count), 0) total_views
    FROM poet o
    JOIN dynasty d USING(dynasty_id)
    LEFT JOIN poem p ON p.poet_id = o.poet_id AND p.status = '已发布'
    GROUP BY o.poet_id, o.poet_name, d.dynasty_name, o.gender, o.poem_count;

CREATE VIEW v_theme_stat AS
    SELECT t.theme_id, t.theme_name, COUNT(p.poem_id) poem_count, COUNT(DISTINCT p.poet_id) poet_count
    FROM theme t
    LEFT JOIN poem_theme pt USING(theme_id)
    LEFT JOIN poem p ON p.poem_id = pt.poem_id AND p.status = '已发布'
    GROUP BY t.theme_id, t.theme_name;

CREATE VIEW v_user_favorite AS
    SELECT f.*, u.username, u.nickname, p.title, p.poet_name, p.status
    FROM favorite f
    JOIN app_user u USING(user_id)
    JOIN v_poem_detail p USING(poem_id);

DELIMITER $$

CREATE FUNCTION fn_poem_avg_score(pid INT)
    RETURNS DECIMAL(3, 2) READS SQL DATA
    RETURN (SELECT COALESCE(AVG(score), 0) FROM `comment` WHERE poem_id = pid AND status = '通过')$$

CREATE FUNCTION fn_is_favorite(uid INT, pid INT)
    RETURNS TINYINT READS SQL DATA
    RETURN EXISTS(SELECT 1 FROM favorite WHERE user_id = uid AND poem_id = pid)$$

CREATE PROCEDURE sp_search_poem(IN kw VARCHAR(200), IN did INT, IN gid INT, IN tid INT)
BEGIN
    SELECT p.*
    FROM v_poem_detail p
    WHERE p.status = '已发布'
        AND (kw IS NULL OR CONCAT_WS(' ', p.title, p.poet_name, p.content, p.famous_line) LIKE CONCAT('%', kw, '%'))
        AND (did IS NULL OR p.dynasty_id = did)
        AND (gid IS NULL OR p.genre_id = gid)
        AND (tid IS NULL OR EXISTS(SELECT 1 FROM poem_theme t WHERE t.poem_id = p.poem_id AND t.theme_id = tid));
END$$

CREATE PROCEDURE sp_dynasty_report()
BEGIN
    SELECT
        d.dynasty_name,
        COUNT(DISTINCT o.poet_id) poet_count,
        COUNT(p.poem_id) poem_count,
        COALESCE(SUM(p.view_count), 0) total_views
    FROM dynasty d
    LEFT JOIN poet o USING(dynasty_id)
    LEFT JOIN poem p ON p.poet_id = o.poet_id AND p.status = '已发布'
    GROUP BY d.dynasty_id, d.dynasty_name
    ORDER BY MIN(d.start_year);
END$$

CREATE TRIGGER trg_poem_before_insert BEFORE INSERT ON poem FOR EACH ROW
BEGIN
    SET NEW.word_count = CHAR_LENGTH(REGEXP_REPLACE(NEW.content, '[[:punct:][:space:]，。、；：？！“”‘’（）《》…—·]', ''));
    IF NEW.word_count < 4 OR (NEW.status = '已发布' AND COALESCE(TRIM(NEW.appreciation), '') = '') THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = '正文不足四字或发布缺少赏析';
    END IF;
    IF NEW.dynasty_id <> (SELECT dynasty_id FROM poet WHERE poet_id = NEW.poet_id) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = '作者朝代不一致';
    END IF;
END$$

CREATE TRIGGER trg_poem_before_update BEFORE UPDATE ON poem FOR EACH ROW
BEGIN
    IF OLD.poem_id <> NEW.poem_id OR OLD.poet_id <> NEW.poet_id OR OLD.title <> NEW.title THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = '禁止修改作品归属或标题';
    END IF;
    SET NEW.word_count = CHAR_LENGTH(REGEXP_REPLACE(NEW.content, '[[:punct:][:space:]，。、；：？！“”‘’（）《》…—·]', ''));
    IF NEW.word_count < 4
        OR (NEW.status = '已发布' AND COALESCE(TRIM(NEW.appreciation), '') = '')
        OR NEW.dynasty_id <> (SELECT dynasty_id FROM poet WHERE poet_id = NEW.poet_id) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = '作品内容或朝代不合法';
    END IF;
END$$

CREATE TRIGGER trg_poem_after_insert AFTER INSERT ON poem FOR EACH ROW
    UPDATE poet
        SET poem_count = poem_count + 1
        WHERE poet_id = NEW.poet_id$$

CREATE TRIGGER trg_poem_after_delete AFTER DELETE ON poem FOR EACH ROW
    UPDATE poet
        SET poem_count = GREATEST(0, poem_count-1)
        WHERE poet_id = OLD.poet_id$$

CREATE TRIGGER trg_comment_before_insert BEFORE INSERT ON `comment` FOR EACH ROW
BEGIN
    IF (SELECT status FROM app_user WHERE user_id = NEW.user_id) <> '正常'
        OR (SELECT status FROM poem WHERE poem_id = NEW.poem_id) <> '已发布' THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = '账号或作品状态不允许评论';
    END IF;
END$$

CREATE TRIGGER trg_comment_after_insert AFTER INSERT ON `comment` FOR EACH ROW
    UPDATE poem
        SET comment_count = (SELECT COUNT(*) FROM `comment` WHERE poem_id = NEW.poem_id AND status = '通过'),
            avg_score = fn_poem_avg_score(NEW.poem_id)
        WHERE poem_id = NEW.poem_id$$

CREATE TRIGGER trg_comment_after_delete AFTER DELETE ON `comment` FOR EACH ROW
    UPDATE poem
        SET comment_count = (SELECT COUNT(*) FROM `comment` WHERE poem_id = OLD.poem_id AND status = '通过'),
            avg_score = fn_poem_avg_score(OLD.poem_id)
        WHERE poem_id = OLD.poem_id$$

CREATE TRIGGER trg_comment_after_update AFTER UPDATE ON `comment` FOR EACH ROW
    UPDATE poem
        SET comment_count = (SELECT COUNT(*) FROM `comment` WHERE poem_id = NEW.poem_id AND status = '通过'),
            avg_score = fn_poem_avg_score(NEW.poem_id)
        WHERE poem_id = NEW.poem_id$$

CREATE TRIGGER trg_favorite_before_insert BEFORE INSERT ON favorite FOR EACH ROW
BEGIN
    IF fn_is_favorite(NEW.user_id, NEW.poem_id) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = '请勿重复收藏';
    END IF;
    IF (SELECT status FROM app_user WHERE user_id = NEW.user_id) <> '正常'
        OR (SELECT status FROM poem WHERE poem_id = NEW.poem_id) <> '已发布' THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = '账号或作品状态不允许收藏';
    END IF;
END$$

CREATE TRIGGER trg_readlog_after_insert AFTER INSERT ON read_log FOR EACH ROW
    UPDATE poem
        SET view_count = view_count + 1
        WHERE poem_id = NEW.poem_id$$

CREATE TRIGGER trg_user_before_delete BEFORE DELETE ON app_user FOR EACH ROW
BEGIN
    IF EXISTS(SELECT 1 FROM favorite WHERE user_id = OLD.user_id)
        OR EXISTS(SELECT 1 FROM `comment` WHERE user_id = OLD.user_id) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = '请先清理收藏与评论';
    END IF;
END$$

DELIMITER ;
