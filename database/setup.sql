CREATE DATABASE IF NOT EXISTS stockflow CHARACTER SET utf8mb4;
USE stockflow;
-- Hibernate creates product and sales tables on first run.
-- Run these practice queries after adding products and orders:
-- SELECT * FROM product WHERE stock <= reorder_level;
-- SELECT product_name, SUM(quantity), SUM(total) FROM sales GROUP BY product_name;
-- SELECT p.name, s.quantity FROM sales s LEFT JOIN product p ON p.id = s.product_id;
