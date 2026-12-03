-- Sample (fictitious) data for SGI Inventory.
-- Run it AFTER sgi_inventarios.sql.

USE sgi_inventarios;

INSERT INTO categoria (nombre, descripcion) VALUES
  ('Herramientas manuales', 'Martillos, destornilladores, alicates y similares'),
  ('Herramientas eléctricas', 'Taladros, pulidoras y sierras'),
  ('Tornillería', 'Tornillos, tuercas, arandelas y chazos'),
  ('Pinturas', 'Pinturas, brochas y rodillos');

INSERT INTO proveedor (nombre_empresa, nit, telefono, correo, direccion) VALUES
  ('Distribuidora Ferretera Andina S.A.S.', '900123456-1', '6015551001', 'ventas@ferreandina.example', 'Calle 10 # 20-30, Bogotá'),
  ('Herramientas del Norte Ltda.', '800987654-2', '6045552002', 'contacto@hnorte.example', 'Carrera 50 # 45-12, Medellín'),
  ('Pinturas y Acabados del Sur', '901555777-3', '6025553003', 'pedidos@pinsur.example', 'Avenida 3N # 15-40, Cali');

INSERT INTO producto (sku, nombre, descripcion, id_categoria, id_proveedor, precio_unitario, stock_actual, stock_minimo)
VALUES
  ('HM-MAR-001', 'Martillo de carpintero 16 oz', 'Mango de fibra de vidrio', 1, 1, 28500.00, 25, 10),
  ('HM-DES-002', 'Destornillador plano 6 mm', 'Punta imantada', 1, 1, 9500.00, 4, 10),
  ('HE-TAL-001', 'Taladro percutor 650 W', 'Incluye maletín y 5 brocas', 2, 2, 189900.00, 6, 3),
  ('TO-TOR-010', 'Caja tornillos drywall 1 pulg x 100', 'Cabeza phillips', 3, 1, 7800.00, 3, 15),
  ('PI-VIN-004', 'Pintura vinilo blanco 1 galón', 'Lavable, acabado mate', 4, 3, 64900.00, 12, 12),
  ('PI-BRO-005', 'Brocha 3 pulgadas', 'Cerda sintética', 4, 3, 6200.00, 30, 8);
