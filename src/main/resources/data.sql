INSERT INTO parcelas (id, nombre, ubicacion, superficie, tipo_cultivo, usuario_id) VALUES
                                                                           (1, 'Los Llanos', 'Antas', 12.50, 'OLIVAR', 1),
                                                                           (2, 'El Almendral', 'Tabernas', 8.25, 'ALMENDRO', 1),
                                                                           (3, 'La Ballabona', 'Antas', 4.10, 'VINEDO', 1),
                                                                           (4, 'La Huerta', 'Huércal-Overa', 3.75, 'CITRICOS', 1),
                                                                           (5, 'El Pistachero', 'Sorbas', 6.80, 'PISTACHO', 1),
                                                                           (6, 'Tomates del Sur', 'Níjar', 5.20, 'TOMATES', 1),
                                                                           (7, 'El Pimiento', 'Pulpí', 3.40, 'PIMIENTOS', 1);

INSERT INTO sensors (
    id, name, model, tipo_sensor, unidad_medida, estado,
    latitud, longitud, codigo, fecha_instalacion, parcela_id,
    usuario_id
) VALUES
      (1, 'Humedad Los Llanos', 'AgroSense H1', 'HUMEDAD', '%', 'ACTIVO',
       37.2430, -1.9170, 'HS-01', '2025-09-15', 1, 1),
      (2, 'Temperatura Almendral', 'AgroSense T1', 'TEMPERATURA', '°C', 'ACTIVO',
       37.0510, -2.3900, 'TA-01', '2025-09-20', 2, 1),
      (3, 'pH Ballabona', 'AgroSense PH1', 'PH', 'pH', 'ACTIVO',
       37.2440, -1.9160, 'PH-01', '2025-10-01', 3, 1),
      (4, 'Caudal Huerta', 'AgroSense A1', 'AGUA', 'L/h', 'ACTIVO',
       37.4050, -1.9330, 'AG-01', '2025-10-10', 4, 1),
      (5, 'Luz Pistachero', 'AgroSense L1', 'LUZ', 'lux', 'ACTIVO',
       37.0990, -2.1230, 'LU-01', '2025-11-05', 5, 1),
      (6, 'Humedad Tomates', 'AgroSense H2', 'HUMEDAD', '%', 'ACTIVO',
       36.9670, -2.2050, 'HS-02', '2026-01-12', 6, 1),
      (7, 'Temperatura Pimiento', 'AgroSense T2', 'TEMPERATURA', '°C', 'ACTIVO',
       37.4110, -1.7450, 'TA-02', '2026-02-18', 7, 1);

INSERT INTO producciones (
    id, producto, cantidad_kg, fecha_recoleccion, calidad, parcela_id
) VALUES
      (1, 'ACEITUNA', 18500.0, '2025-11-18', 'EXTRA', 1),
      (2, 'ALMENDRA', 4200.0, '2025-09-10', 'PRIMERA', 2),
      (3, 'UVA', 7600.0, '2025-09-25', 'EXTRA', 3),
      (4, 'NARANJA', 12300.0, '2026-02-15', 'PRIMERA', 4),
      (5, 'PISTACHO', 3100.0, '2025-10-05', 'EXTRA', 5),
      (6, 'TOMATE', 8900.0, '2026-06-20', 'SEGUNDA', 6),
      (7, 'PIMIENTO', 5400.0, '2026-07-12', 'PRIMERA', 7);