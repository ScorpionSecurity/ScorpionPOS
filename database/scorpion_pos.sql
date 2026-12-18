-- =====================================================================
--  SCORPION POS - Punto de venta para tienda
--  Base de datos para MySQL 8.0 o superior
--
--  Importar desde la terminal (en la carpeta database):
--      mysql -u root -p < scorpion_pos.sql
--  (si su usuario root no tiene contraseña:  mysql -u root < scorpion_pos.sql)
--  o en MySQL Workbench: File > Open SQL Script, y ejecutar todo (rayo).
--
--  ATENCION: crea (o reemplaza) la base de datos scorpion_pos.
--
--  Usuarios iniciales (cambie las contraseñas al entrar, en Mi perfil):
--      admin   / admin123    (Administrador)
--      cajero  / cajero123   (Cajero)
--  Desarrollado por Scorpion Security - San Juan del Rio, Qro.
-- =====================================================================

SET NAMES utf8mb4;

DROP DATABASE IF EXISTS `scorpion_pos`;
CREATE DATABASE `scorpion_pos` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE `scorpion_pos`;

-- ---------------------------------------------------------------------
-- Configuracion del negocio (pantalla Configuracion)
-- ---------------------------------------------------------------------
CREATE TABLE `settings` (
  `skey`   VARCHAR(60)  NOT NULL,
  `svalue` VARCHAR(255) NOT NULL DEFAULT '',
  PRIMARY KEY (`skey`)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Usuarios del sistema
-- ---------------------------------------------------------------------
CREATE TABLE `users` (
  `id`        INT          NOT NULL AUTO_INCREMENT,
  `full_name` VARCHAR(100) NOT NULL,
  `username`  VARCHAR(40)  NOT NULL,
  `password`  VARCHAR(255) NOT NULL COMMENT 'Hash PBKDF2',
  `role`      VARCHAR(20)  NOT NULL DEFAULT 'Cajero',
  `phone`     VARCHAR(20)  DEFAULT NULL,
  `email`     VARCHAR(120) DEFAULT NULL,
  `active`    TINYINT(1)   NOT NULL DEFAULT 1,
  `created`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uq_users_username` (`username`),
  CONSTRAINT `chk_users_role` CHECK (`role` IN ('Administrador', 'Cajero'))
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Catalogos
-- ---------------------------------------------------------------------
CREATE TABLE `categories` (
  `id`   INT         NOT NULL AUTO_INCREMENT,
  `name` VARCHAR(60) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uq_categories_name` (`name`)
) ENGINE=InnoDB;

CREATE TABLE `suppliers` (
  `id`      INT          NOT NULL AUTO_INCREMENT,
  `name`    VARCHAR(120) NOT NULL,
  `contact` VARCHAR(100) DEFAULT NULL,
  `phone`   VARCHAR(20)  DEFAULT NULL,
  `email`   VARCHAR(120) DEFAULT NULL,
  `address` VARCHAR(200) DEFAULT NULL,
  `created` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB;

CREATE TABLE `customers` (
  `id`        INT          NOT NULL AUTO_INCREMENT,
  `full_name` VARCHAR(120) NOT NULL,
  `phone`     VARCHAR(20)  DEFAULT NULL,
  `email`     VARCHAR(120) DEFAULT NULL,
  `rfc`       VARCHAR(13)  DEFAULT NULL,
  `address`   VARCHAR(200) DEFAULT NULL,
  `created`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB;

CREATE TABLE `products` (
  `id`          INT           NOT NULL AUTO_INCREMENT,
  `barcode`     VARCHAR(40)   NOT NULL,
  `name`        VARCHAR(120)  NOT NULL,
  `category_id` INT           DEFAULT NULL,
  `cost_price`  DECIMAL(10,2) NOT NULL DEFAULT 0.00,
  `sale_price`  DECIMAL(10,2) NOT NULL,
  `stock`       INT           NOT NULL DEFAULT 0,
  `min_stock`   INT           NOT NULL DEFAULT 5,
  `active`      TINYINT(1)    NOT NULL DEFAULT 1,
  `created`     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated`     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uq_products_barcode` (`barcode`),
  KEY `idx_products_name` (`name`),
  CONSTRAINT `fk_products_category` FOREIGN KEY (`category_id`) REFERENCES `categories` (`id`)
    ON UPDATE CASCADE ON DELETE SET NULL,
  CONSTRAINT `chk_products_stock` CHECK (`stock` >= 0),
  CONSTRAINT `chk_products_prices` CHECK (`sale_price` >= 0 AND `cost_price` >= 0)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Ventas
-- ---------------------------------------------------------------------
CREATE TABLE `sales` (
  `id`             INT           NOT NULL AUTO_INCREMENT,
  `sale_date`      DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `customer_id`    INT           NOT NULL DEFAULT 1,
  `user_id`        INT           NOT NULL,
  `total`          DECIMAL(12,2) NOT NULL,
  `payment_method` VARCHAR(20)   NOT NULL DEFAULT 'Efectivo',
  `amount_paid`    DECIMAL(12,2) DEFAULT NULL,
  `change_given`   DECIMAL(12,2) DEFAULT NULL,
  `status`         VARCHAR(12)   NOT NULL DEFAULT 'Pagada',
  `cancelled_at`   DATETIME      DEFAULT NULL,
  `cancelled_by`   INT           DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_sales_date` (`sale_date`),
  CONSTRAINT `fk_sales_customer` FOREIGN KEY (`customer_id`) REFERENCES `customers` (`id`) ON UPDATE CASCADE,
  CONSTRAINT `fk_sales_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON UPDATE CASCADE,
  CONSTRAINT `chk_sales_status` CHECK (`status` IN ('Pagada', 'Cancelada'))
) ENGINE=InnoDB;

CREATE TABLE `sale_details` (
  `id`         INT           NOT NULL AUTO_INCREMENT,
  `sale_id`    INT           NOT NULL,
  `product_id` INT           NOT NULL,
  `quantity`   INT           NOT NULL,
  `price`      DECIMAL(10,2) NOT NULL,
  `cost`       DECIMAL(10,2) NOT NULL DEFAULT 0.00,
  `subtotal`   DECIMAL(12,2) NOT NULL,
  PRIMARY KEY (`id`),
  CONSTRAINT `fk_sd_sale` FOREIGN KEY (`sale_id`) REFERENCES `sales` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_sd_product` FOREIGN KEY (`product_id`) REFERENCES `products` (`id`) ON UPDATE CASCADE,
  CONSTRAINT `chk_sd_quantity` CHECK (`quantity` > 0)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Entradas de mercancia (compras a proveedores)
-- ---------------------------------------------------------------------
CREATE TABLE `purchases` (
  `id`          INT           NOT NULL AUTO_INCREMENT,
  `created`     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `supplier_id` INT           NOT NULL,
  `user_id`     INT           NOT NULL,
  `total`       DECIMAL(12,2) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_purchases_date` (`created`),
  CONSTRAINT `fk_purchases_supplier` FOREIGN KEY (`supplier_id`) REFERENCES `suppliers` (`id`) ON UPDATE CASCADE,
  CONSTRAINT `fk_purchases_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE `purchase_details` (
  `id`          INT           NOT NULL AUTO_INCREMENT,
  `purchase_id` INT           NOT NULL,
  `product_id`  INT           NOT NULL,
  `quantity`    INT           NOT NULL,
  `cost`        DECIMAL(10,2) NOT NULL,
  `subtotal`    DECIMAL(12,2) NOT NULL,
  PRIMARY KEY (`id`),
  CONSTRAINT `fk_pd_purchase` FOREIGN KEY (`purchase_id`) REFERENCES `purchases` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_pd_product` FOREIGN KEY (`product_id`) REFERENCES `products` (`id`) ON UPDATE CASCADE,
  CONSTRAINT `chk_pd_quantity` CHECK (`quantity` > 0)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Historial de cortes de caja
-- ---------------------------------------------------------------------
CREATE TABLE `cash_cuts` (
  `id`            INT           NOT NULL AUTO_INCREMENT,
  `cut_date`      DATE          NOT NULL,
  `user_id`       INT           NOT NULL,
  `opening_cash`  DECIMAL(12,2) NOT NULL DEFAULT 0.00,
  `cash_total`    DECIMAL(12,2) NOT NULL DEFAULT 0.00,
  `card_total`    DECIMAL(12,2) NOT NULL DEFAULT 0.00,
  `transfer_total` DECIMAL(12,2) NOT NULL DEFAULT 0.00,
  `grand_total`   DECIMAL(12,2) NOT NULL DEFAULT 0.00,
  `created`       DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  CONSTRAINT `fk_cuts_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON UPDATE CASCADE
) ENGINE=InnoDB;

-- =====================================================================
-- Datos iniciales
-- =====================================================================
INSERT INTO `settings` (`skey`, `svalue`) VALUES
  ('business.name', 'Mi Tienda'),
  ('business.address', 'Av. Principal 123, Centro'),
  ('business.phone', ''),
  ('business.rfc', ''),
  ('ticket.footer', '¡Gracias por su compra, vuelva pronto!'),
  ('ticket.paper_mm', '80'),
  ('ticket.iva_percent', '16'),
  ('inventory.min_stock', '5');

-- Contraseñas iniciales: admin123 y cajero123 (cifradas con PBKDF2)
INSERT INTO `users` (`id`, `full_name`, `username`, `password`, `role`) VALUES
  (1, 'Administrador', 'admin', 'pbkdf2$120000$IsIwBRs6QzUHo0MkFUVvLA==$zrYp4er4pzaj8TJYn/lMxIREfkRlf71sPBfKqUoAoT4=', 'Administrador'),
  (2, 'Cajero de mostrador', 'cajero', 'pbkdf2$120000$aYCLxtCP6Q7+qiYC+bKE2Q==$CQrRcQe2AZ8XvdF89Sl9S6KGp2k9Sr4D+mSbXAl0Juc=', 'Cajero');

-- El cliente 1 es obligatorio: se usa en las ventas sin cliente registrado
INSERT INTO `customers` (`id`, `full_name`) VALUES (1, 'Público en general');
INSERT INTO `customers` (`full_name`, `phone`, `email`, `rfc`) VALUES
  ('María López Hernández', '4271234567', 'maria.lopez@correo.com', 'LOHM850312AB1');

INSERT INTO `categories` (`id`, `name`) VALUES
  (1, 'Abarrotes'), (2, 'Bebidas'), (3, 'Botanas'), (4, 'Lácteos'), (5, 'Limpieza'), (6, 'Dulces');

INSERT INTO `suppliers` (`id`, `name`, `contact`, `phone`, `email`, `address`) VALUES
  (1, 'Distribuidora del Centro', 'Juan Pérez', '4421112233', 'ventas@distcentro.mx', 'Querétaro, Qro.'),
  (2, 'Bebidas y Refrescos del Bajío', 'Laura Gómez', '4422223344', 'pedidos@bebidasbajio.mx', 'San Juan del Río, Qro.');

INSERT INTO `products` (`barcode`, `name`, `category_id`, `cost_price`, `sale_price`, `stock`, `min_stock`) VALUES
  ('7501055300075', 'Refresco de cola 600 ml', 2, 12.50, 18.00, 48, 12),
  ('7501055363278', 'Agua natural 1 L', 2, 7.00, 12.00, 36, 12),
  ('7501000611201', 'Papas fritas sal 45 g', 3, 11.00, 17.00, 24, 6),
  ('7501020515301', 'Leche entera 1 L', 4, 21.00, 27.00, 20, 8),
  ('7501000912209', 'Pan de caja blanco', 1, 32.00, 42.00, 10, 4),
  ('7501008042953', 'Arroz 1 kg', 1, 22.00, 30.00, 15, 5),
  ('7501025403016', 'Frijol negro 1 kg', 1, 28.00, 38.00, 12, 5),
  ('7501026005707', 'Aceite vegetal 1 L', 1, 36.00, 48.00, 9, 4),
  ('7501199413013', 'Detergente en polvo 1 kg', 5, 33.00, 45.00, 3, 5),
  ('7501024567891', 'Chocolate en barra', 6, 9.00, 15.00, 30, 10);
