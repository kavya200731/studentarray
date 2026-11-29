CREATE DATABASE student_array_db;

USE student_array_db;

CREATE TABLE students (
    student_id INT PRIMARY KEY,
    student_name VARCHAR(100),
    department VARCHAR(50),
    age INT,
    marks DOUBLE
);

INSERT INTO students VALUES
(1, 'Kavya', 'CSE', 20, 85.5),
(2, 'Hari', 'ECE', 21, 90.0),
(3, 'Navya', 'CSE', 20, 88.5),
(4, 'Priya', 'IT', 19, 78.5);