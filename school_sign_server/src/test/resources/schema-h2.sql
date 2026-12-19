DROP TABLE IF EXISTS srecord;
DROP TABLE IF EXISTS kecheng;
DROP TABLE IF EXISTS stucent;
DROP TABLE IF EXISTS tercher;

CREATE TABLE tercher (
  id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  account VARCHAR(255),
  pwd VARCHAR(255),
  phone VARCHAR(255),
  name VARCHAR(255)
);

CREATE TABLE stucent (
  id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  account VARCHAR(255),
  name VARCHAR(255),
  pic VARCHAR(255),
  phone VARCHAR(255),
  banji VARCHAR(255)
);

CREATE TABLE kecheng (
  id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(255),
  address VARCHAR(255),
  time VARCHAR(111),
  tid INT
);

CREATE TABLE srecord (
  id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  sid INT,
  kid INT,
  time VARCHAR(111)
);

INSERT INTO tercher (id, account, pwd, phone, name) VALUES (4, 'TH001', '123456', '13511112222', '张大帅');
INSERT INTO stucent (id, account, name, pic, phone, banji) VALUES (15, '1001', '王洁', 'http://localhost:8080/tangyan.png', '13511113333', '计算机3班');
INSERT INTO kecheng (id, name, address, time, tid) VALUES (1, '软件工程理论', '6A-204', '2026-12-20 15:00', 4);
INSERT INTO srecord (id, sid, kid, time) VALUES (1, 15, 1, '2026-12-20 14:55');
