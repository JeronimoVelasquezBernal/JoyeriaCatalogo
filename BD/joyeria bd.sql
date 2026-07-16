CREATE DATABASE joyeriagigi18k_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
SELECT * FROM joyeriagigi18k_db.usuarios;
USE joyeriagigi18k_db;
SET SQL_SAFE_UPDATES = 0;
SET FOREIGN_KEY_CHECKS = 0;
DELETE FROM carrito_items;
DELETE FROM pedido_items;
DELETE FROM favoritos;
DELETE FROM productos;
SET FOREIGN_KEY_CHECKS = 1;
SET SQL_SAFE_UPDATES = 1;
USE joyeriagigi18k_db;
SET FOREIGN_KEY_CHECKS = 0;
SET SQL_SAFE_UPDATES = 0;
USE joyeriagigi18k_db;
SET SQL_SAFE_UPDATES = 0;
SET FOREIGN_KEY_CHECKS = 0;

DELETE FROM carrito_items WHERE producto_id IN (SELECT id FROM productos WHERE imagen_url = '/images/default.jpg');
DELETE FROM pedido_items WHERE producto_id IN (SELECT id FROM productos WHERE imagen_url = '/images/default.jpg');
DELETE FROM favoritos WHERE producto_id IN (SELECT id FROM productos WHERE imagen_url = '/images/default.jpg');
DELETE FROM productos WHERE imagen_url = '/images/default.jpg';

SET FOREIGN_KEY_CHECKS = 1;
SET SQL_SAFE_UPDATES = 1;









USE joyeriagigi18k_db;
SELECT * FROM joyeriagigi18k_db.usuarios;
