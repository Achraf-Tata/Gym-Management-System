CREATE TABLE IF NOT EXISTS `user` (
    username VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL PRIMARY KEY,
    password VARCHAR(255) NOT NULL
);

CREATE TABLE IF NOT EXISTS coach (
    coachid VARCHAR(50) NOT NULL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    address VARCHAR(255),
    gender VARCHAR(20),
    phone VARCHAR(30),
    status VARCHAR(30),
    picture VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS member (
    id INT AUTO_INCREMENT PRIMARY KEY,
    email VARCHAR(100),
    memberid VARCHAR(50) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    address VARCHAR(255),
    phone VARCHAR(30),
    gender VARCHAR(20),
    schedule VARCHAR(50),
    startDate DATE,
    endDate DATE,
    price DOUBLE,
    status VARCHAR(30),
    picture VARCHAR(255)
);
