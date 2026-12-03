-- MySQL Workbench Forward Engineering
-- Evidencia: GA6-220501096-AA2-EV03 — Script de base de datos del proyecto
-- Exportado desde el modelo EER de MySQL Workbench (sgi_inventarios.mwb,
-- construido en GA6-220501096-AA2-EV02) y corregido para incluir los
-- CHECK constraints del diseño original, que el reverse/forward
-- engineering de Workbench no conserva de forma nativa.

SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0;
SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0;
SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION';

-- -----------------------------------------------------
-- Schema sgi_inventarios
-- -----------------------------------------------------
CREATE SCHEMA IF NOT EXISTS `sgi_inventarios` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci ;
USE `sgi_inventarios` ;

-- -----------------------------------------------------
-- Table `sgi_inventarios`.`categoria`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `sgi_inventarios`.`categoria` (
  `id_categoria` INT NOT NULL AUTO_INCREMENT,
  `nombre` VARCHAR(50) NOT NULL,
  `descripcion` VARCHAR(150) NULL DEFAULT NULL,
  PRIMARY KEY (`id_categoria`),
  UNIQUE INDEX `nombre` (`nombre` ASC) VISIBLE)
ENGINE = InnoDB
DEFAULT CHARACTER SET = utf8mb4
COLLATE = utf8mb4_unicode_ci;


-- -----------------------------------------------------
-- Table `sgi_inventarios`.`proveedor`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `sgi_inventarios`.`proveedor` (
  `id_proveedor` INT NOT NULL AUTO_INCREMENT,
  `nombre_empresa` VARCHAR(80) NOT NULL,
  `nit` VARCHAR(20) NOT NULL,
  `telefono` VARCHAR(20) NULL DEFAULT NULL,
  `correo` VARCHAR(80) NULL DEFAULT NULL,
  `direccion` VARCHAR(120) NULL DEFAULT NULL,
  PRIMARY KEY (`id_proveedor`),
  UNIQUE INDEX `nit` (`nit` ASC) VISIBLE)
ENGINE = InnoDB
DEFAULT CHARACTER SET = utf8mb4
COLLATE = utf8mb4_unicode_ci;


-- -----------------------------------------------------
-- Table `sgi_inventarios`.`usuario`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `sgi_inventarios`.`usuario` (
  `id_usuario` INT NOT NULL AUTO_INCREMENT,
  `nombre` VARCHAR(50) NOT NULL,
  `apellido` VARCHAR(50) NOT NULL,
  `correo` VARCHAR(80) NOT NULL,
  `contrasena_hash` VARCHAR(255) NOT NULL,
  `rol` ENUM('admin', 'bodeguero') NOT NULL DEFAULT 'bodeguero',
  `estado` TINYINT(1) NOT NULL DEFAULT '1',
  PRIMARY KEY (`id_usuario`),
  UNIQUE INDEX `correo` (`correo` ASC) VISIBLE)
ENGINE = InnoDB
DEFAULT CHARACTER SET = utf8mb4
COLLATE = utf8mb4_unicode_ci;


-- -----------------------------------------------------
-- Table `sgi_inventarios`.`ordencompra`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `sgi_inventarios`.`ordencompra` (
  `id_orden` INT NOT NULL AUTO_INCREMENT,
  `id_proveedor` INT NOT NULL,
  `id_usuario` INT NOT NULL,
  `fecha_orden` DATE NOT NULL,
  `estado` ENUM('pendiente', 'confirmada', 'recibida') NOT NULL DEFAULT 'pendiente',
  `total` DECIMAL(10,2) NOT NULL DEFAULT '0.00',
  PRIMARY KEY (`id_orden`),
  INDEX `fk_orden_proveedor` (`id_proveedor` ASC) VISIBLE,
  INDEX `fk_orden_usuario` (`id_usuario` ASC) VISIBLE,
  INDEX `idx_orden_estado` (`estado` ASC) VISIBLE,
  CONSTRAINT `fk_orden_proveedor`
    FOREIGN KEY (`id_proveedor`)
    REFERENCES `sgi_inventarios`.`proveedor` (`id_proveedor`)
    ON DELETE RESTRICT
    ON UPDATE RESTRICT,
  CONSTRAINT `fk_orden_usuario`
    FOREIGN KEY (`id_usuario`)
    REFERENCES `sgi_inventarios`.`usuario` (`id_usuario`)
    ON DELETE RESTRICT
    ON UPDATE RESTRICT,
  CONSTRAINT `chk_ordencompra_total`
    CHECK (`total` >= 0))
ENGINE = InnoDB
DEFAULT CHARACTER SET = utf8mb4
COLLATE = utf8mb4_unicode_ci;


-- -----------------------------------------------------
-- Table `sgi_inventarios`.`producto`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `sgi_inventarios`.`producto` (
  `id_producto` INT NOT NULL AUTO_INCREMENT,
  `sku` VARCHAR(20) NOT NULL,
  `nombre` VARCHAR(80) NOT NULL,
  `descripcion` VARCHAR(200) NULL DEFAULT NULL,
  `id_categoria` INT NOT NULL,
  `id_proveedor` INT NOT NULL,
  `precio_unitario` DECIMAL(10,2) NOT NULL,
  `stock_actual` INT NOT NULL DEFAULT '0',
  `stock_minimo` INT NOT NULL DEFAULT '0',
  PRIMARY KEY (`id_producto`),
  UNIQUE INDEX `sku` (`sku` ASC) VISIBLE,
  INDEX `fk_producto_categoria` (`id_categoria` ASC) VISIBLE,
  INDEX `fk_producto_proveedor` (`id_proveedor` ASC) VISIBLE,
  INDEX `idx_producto_stock_bajo` (`stock_actual` ASC, `stock_minimo` ASC) VISIBLE,
  CONSTRAINT `fk_producto_categoria`
    FOREIGN KEY (`id_categoria`)
    REFERENCES `sgi_inventarios`.`categoria` (`id_categoria`)
    ON DELETE RESTRICT
    ON UPDATE RESTRICT,
  CONSTRAINT `fk_producto_proveedor`
    FOREIGN KEY (`id_proveedor`)
    REFERENCES `sgi_inventarios`.`proveedor` (`id_proveedor`)
    ON DELETE RESTRICT
    ON UPDATE RESTRICT,
  CONSTRAINT `chk_producto_precio_unitario`
    CHECK (`precio_unitario` >= 0),
  CONSTRAINT `chk_producto_stock_actual`
    CHECK (`stock_actual` >= 0),
  CONSTRAINT `chk_producto_stock_minimo`
    CHECK (`stock_minimo` >= 0))
ENGINE = InnoDB
DEFAULT CHARACTER SET = utf8mb4
COLLATE = utf8mb4_unicode_ci;


-- -----------------------------------------------------
-- Table `sgi_inventarios`.`detalleordencompra`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `sgi_inventarios`.`detalleordencompra` (
  `id_detalle` INT NOT NULL AUTO_INCREMENT,
  `id_orden` INT NOT NULL,
  `id_producto` INT NOT NULL,
  `cantidad` INT NOT NULL,
  `precio_unitario` DECIMAL(10,2) NOT NULL,
  `subtotal` DECIMAL(10,2) NOT NULL,
  PRIMARY KEY (`id_detalle`),
  UNIQUE INDEX `uq_orden_producto` (`id_orden` ASC, `id_producto` ASC) VISIBLE,
  INDEX `fk_detalle_producto` (`id_producto` ASC) VISIBLE,
  CONSTRAINT `fk_detalle_orden`
    FOREIGN KEY (`id_orden`)
    REFERENCES `sgi_inventarios`.`ordencompra` (`id_orden`)
    ON DELETE CASCADE
    ON UPDATE RESTRICT,
  CONSTRAINT `fk_detalle_producto`
    FOREIGN KEY (`id_producto`)
    REFERENCES `sgi_inventarios`.`producto` (`id_producto`)
    ON DELETE RESTRICT
    ON UPDATE RESTRICT,
  CONSTRAINT `chk_detalle_cantidad`
    CHECK (`cantidad` > 0),
  CONSTRAINT `chk_detalle_precio_unitario`
    CHECK (`precio_unitario` >= 0),
  CONSTRAINT `chk_detalle_subtotal`
    CHECK (`subtotal` >= 0))
ENGINE = InnoDB
DEFAULT CHARACTER SET = utf8mb4
COLLATE = utf8mb4_unicode_ci;


-- -----------------------------------------------------
-- Table `sgi_inventarios`.`movimientoinventario`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `sgi_inventarios`.`movimientoinventario` (
  `id_movimiento` INT NOT NULL AUTO_INCREMENT,
  `id_producto` INT NOT NULL,
  `id_usuario` INT NOT NULL,
  `id_orden` INT NULL DEFAULT NULL,
  `tipo_movimiento` ENUM('entrada', 'salida', 'ajuste') NOT NULL,
  `cantidad` INT NOT NULL,
  `fecha_movimiento` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id_movimiento`),
  INDEX `fk_movimiento_producto` (`id_producto` ASC) VISIBLE,
  INDEX `fk_movimiento_usuario` (`id_usuario` ASC) VISIBLE,
  INDEX `fk_movimiento_orden` (`id_orden` ASC) VISIBLE,
  INDEX `idx_movimiento_fecha` (`fecha_movimiento` ASC) VISIBLE,
  CONSTRAINT `fk_movimiento_orden`
    FOREIGN KEY (`id_orden`)
    REFERENCES `sgi_inventarios`.`ordencompra` (`id_orden`)
    ON DELETE SET NULL
    ON UPDATE RESTRICT,
  CONSTRAINT `fk_movimiento_producto`
    FOREIGN KEY (`id_producto`)
    REFERENCES `sgi_inventarios`.`producto` (`id_producto`)
    ON DELETE RESTRICT
    ON UPDATE RESTRICT,
  CONSTRAINT `fk_movimiento_usuario`
    FOREIGN KEY (`id_usuario`)
    REFERENCES `sgi_inventarios`.`usuario` (`id_usuario`)
    ON DELETE RESTRICT
    ON UPDATE RESTRICT,
  CONSTRAINT `chk_movimiento_cantidad`
    CHECK (`cantidad` > 0))
ENGINE = InnoDB
DEFAULT CHARACTER SET = utf8mb4
COLLATE = utf8mb4_unicode_ci;


SET SQL_MODE=@OLD_SQL_MODE;
SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS;
SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS;
