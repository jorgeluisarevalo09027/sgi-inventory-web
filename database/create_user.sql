-- Creates the application user with the minimum privileges (CRUD only).
-- Run it with an administrator account (for example root) in MySQL Workbench.
-- Replace CHANGE_ME with your own password before running it. Do not commit the real password.

CREATE USER IF NOT EXISTS 'sgi_app'@'localhost' IDENTIFIED BY 'CHANGE_ME';

GRANT SELECT, INSERT, UPDATE, DELETE ON sgi_inventarios.* TO 'sgi_app'@'localhost';

FLUSH PRIVILEGES;

SHOW GRANTS FOR 'sgi_app'@'localhost';