CREATE DATABASE product_manager_db;

CREATE USER product_manager_user with password '123456';

GRANT ALL PRIVILEGES ON DATABASE product_manager_db TO product_manager_user;

GRANT ALL ON SCHEMA public TO product_manager_user;
