-- Recetas ficticias iniciales (las mismas que tenía la app)

INSERT INTO recetas (id, titulo, tipo, descripcion, producto_id) VALUES (1, 'Pisco Sour Tradicional', 'COCTEL', 'El clásico chileno, cremoso y equilibrado.', 1);
INSERT INTO receta_ingredientes (receta_id, ingrediente_id, cantidad) VALUES (1, 10, '3 oz');
INSERT INTO receta_ingredientes (receta_id, ingrediente_id, cantidad) VALUES (1, 1, '1 sobre');
INSERT INTO receta_ingredientes (receta_id, ingrediente_id, cantidad) VALUES (1, 62, '1 unidad');
INSERT INTO receta_ingredientes (receta_id, ingrediente_id, cantidad) VALUES (1, 63, '3 gotas');
INSERT INTO receta_ingredientes (receta_id, ingrediente_id, cantidad) VALUES (1, 60, '1 taza');
INSERT INTO receta_pasos (receta_id, orden, paso) VALUES (1, 0, 'Agregar el pisco, Our Sour Limón y la clara a la coctelera.');
INSERT INTO receta_pasos (receta_id, orden, paso) VALUES (1, 1, 'Añadir hielo y agitar fuerte por 15 segundos.');
INSERT INTO receta_pasos (receta_id, orden, paso) VALUES (1, 2, 'Colar en una copa y terminar con gotas de amargo de angostura.');

INSERT INTO recetas (id, titulo, tipo, descripcion, producto_id) VALUES (2, 'Mojito Clásico', 'COCTEL', 'Refrescante, mentolado y cítrico.', 5);
INSERT INTO receta_ingredientes (receta_id, ingrediente_id, cantidad) VALUES (2, 13, '2 oz');
INSERT INTO receta_ingredientes (receta_id, ingrediente_id, cantidad) VALUES (2, 5, '1 sobre');
INSERT INTO receta_ingredientes (receta_id, ingrediente_id, cantidad) VALUES (2, 32, '8 hojas');
INSERT INTO receta_ingredientes (receta_id, ingrediente_id, cantidad) VALUES (2, 51, '100 ml');
INSERT INTO receta_ingredientes (receta_id, ingrediente_id, cantidad) VALUES (2, 60, '1 taza');
INSERT INTO receta_pasos (receta_id, orden, paso) VALUES (2, 0, 'Machacar suavemente la menta en el vaso.');
INSERT INTO receta_pasos (receta_id, orden, paso) VALUES (2, 1, 'Agregar Our Sour Mojito, el ron y el hielo.');
INSERT INTO receta_pasos (receta_id, orden, paso) VALUES (2, 2, 'Completar con soda y revolver.');

INSERT INTO recetas (id, titulo, tipo, descripcion, producto_id) VALUES (3, 'Gin Tonic Cítrico', 'COCTEL', 'Un gin tonic con un toque de limón Our Sour.', 1);
INSERT INTO receta_ingredientes (receta_id, ingrediente_id, cantidad) VALUES (3, 11, '2 oz');
INSERT INTO receta_ingredientes (receta_id, ingrediente_id, cantidad) VALUES (3, 50, '150 ml');
INSERT INTO receta_ingredientes (receta_id, ingrediente_id, cantidad) VALUES (3, 1, '1/2 sobre');
INSERT INTO receta_ingredientes (receta_id, ingrediente_id, cantidad) VALUES (3, 30, '1 rodaja');
INSERT INTO receta_ingredientes (receta_id, ingrediente_id, cantidad) VALUES (3, 60, '1 taza');
INSERT INTO receta_pasos (receta_id, orden, paso) VALUES (3, 0, 'Llenar una copa balón con hielo.');
INSERT INTO receta_pasos (receta_id, orden, paso) VALUES (3, 1, 'Agregar el gin y Our Sour Limón.');
INSERT INTO receta_pasos (receta_id, orden, paso) VALUES (3, 2, 'Completar con agua tónica y decorar con limón.');

INSERT INTO recetas (id, titulo, tipo, descripcion, producto_id) VALUES (4, 'Maracuyá Sour', 'COCTEL', 'La versión tropical del pisco sour.', 2);
INSERT INTO receta_ingredientes (receta_id, ingrediente_id, cantidad) VALUES (4, 10, '3 oz');
INSERT INTO receta_ingredientes (receta_id, ingrediente_id, cantidad) VALUES (4, 2, '1 sobre');
INSERT INTO receta_ingredientes (receta_id, ingrediente_id, cantidad) VALUES (4, 62, '1 unidad');
INSERT INTO receta_ingredientes (receta_id, ingrediente_id, cantidad) VALUES (4, 60, '1 taza');
INSERT INTO receta_pasos (receta_id, orden, paso) VALUES (4, 0, 'Agregar todos los ingredientes a la coctelera.');
INSERT INTO receta_pasos (receta_id, orden, paso) VALUES (4, 1, 'Agitar fuerte por 15 segundos.');
INSERT INTO receta_pasos (receta_id, orden, paso) VALUES (4, 2, 'Colar y servir en copa fría.');

INSERT INTO recetas (id, titulo, tipo, descripcion, producto_id) VALUES (5, 'Margarita', 'COCTEL', 'Tequila, naranja y limón con borde de sal.', 1);
INSERT INTO receta_ingredientes (receta_id, ingrediente_id, cantidad) VALUES (5, 14, '2 oz');
INSERT INTO receta_ingredientes (receta_id, ingrediente_id, cantidad) VALUES (5, 20, '1 oz');
INSERT INTO receta_ingredientes (receta_id, ingrediente_id, cantidad) VALUES (5, 1, '1 sobre');
INSERT INTO receta_ingredientes (receta_id, ingrediente_id, cantidad) VALUES (5, 64, 'Para el borde');
INSERT INTO receta_ingredientes (receta_id, ingrediente_id, cantidad) VALUES (5, 60, '1 taza');
INSERT INTO receta_pasos (receta_id, orden, paso) VALUES (5, 0, 'Escarchar el borde de la copa con sal.');
INSERT INTO receta_pasos (receta_id, orden, paso) VALUES (5, 1, 'Agitar tequila, triple sec, Our Sour Limón y hielo.');
INSERT INTO receta_pasos (receta_id, orden, paso) VALUES (5, 2, 'Colar en la copa escarchada.');

INSERT INTO recetas (id, titulo, tipo, descripcion, producto_id) VALUES (6, 'Daiquiri de Mango', 'COCTEL', 'Frozen, dulce y tropical.', 3);
INSERT INTO receta_ingredientes (receta_id, ingrediente_id, cantidad) VALUES (6, 13, '2 oz');
INSERT INTO receta_ingredientes (receta_id, ingrediente_id, cantidad) VALUES (6, 3, '1 sobre');
INSERT INTO receta_ingredientes (receta_id, ingrediente_id, cantidad) VALUES (6, 60, '2 tazas');
INSERT INTO receta_pasos (receta_id, orden, paso) VALUES (6, 0, 'Licuar el ron, Our Sour Mango y el hielo.');
INSERT INTO receta_pasos (receta_id, orden, paso) VALUES (6, 1, 'Servir en copa y decorar con una rodaja de fruta.');

INSERT INTO recetas (id, titulo, tipo, descripcion, producto_id) VALUES (7, 'Moscow Mule', 'COCTEL', 'Vodka y jengibre, servido bien frío.', 6);
INSERT INTO receta_ingredientes (receta_id, ingrediente_id, cantidad) VALUES (7, 12, '2 oz');
INSERT INTO receta_ingredientes (receta_id, ingrediente_id, cantidad) VALUES (7, 6, '1 sobre');
INSERT INTO receta_ingredientes (receta_id, ingrediente_id, cantidad) VALUES (7, 51, '120 ml');
INSERT INTO receta_ingredientes (receta_id, ingrediente_id, cantidad) VALUES (7, 30, '1/2 unidad');
INSERT INTO receta_ingredientes (receta_id, ingrediente_id, cantidad) VALUES (7, 60, '1 taza');
INSERT INTO receta_pasos (receta_id, orden, paso) VALUES (7, 0, 'Llenar un vaso de cobre con hielo.');
INSERT INTO receta_pasos (receta_id, orden, paso) VALUES (7, 1, 'Agregar el vodka y Our Sour Jengibre.');
INSERT INTO receta_pasos (receta_id, orden, paso) VALUES (7, 2, 'Completar con soda y decorar con limón.');

INSERT INTO recetas (id, titulo, tipo, descripcion, producto_id) VALUES (8, 'Whisky Sour', 'COCTEL', 'Intenso, cítrico y sedoso.', 1);
INSERT INTO receta_ingredientes (receta_id, ingrediente_id, cantidad) VALUES (8, 15, '2 oz');
INSERT INTO receta_ingredientes (receta_id, ingrediente_id, cantidad) VALUES (8, 1, '1 sobre');
INSERT INTO receta_ingredientes (receta_id, ingrediente_id, cantidad) VALUES (8, 62, '1 unidad');
INSERT INTO receta_ingredientes (receta_id, ingrediente_id, cantidad) VALUES (8, 63, '2 gotas');
INSERT INTO receta_ingredientes (receta_id, ingrediente_id, cantidad) VALUES (8, 60, '1 taza');
INSERT INTO receta_pasos (receta_id, orden, paso) VALUES (8, 0, 'Agitar en seco el whisky, Our Sour Limón y la clara.');
INSERT INTO receta_pasos (receta_id, orden, paso) VALUES (8, 1, 'Agregar hielo y agitar nuevamente.');
INSERT INTO receta_pasos (receta_id, orden, paso) VALUES (8, 2, 'Colar en vaso corto con hielo y añadir angostura.');

INSERT INTO recetas (id, titulo, tipo, descripcion, producto_id) VALUES (9, 'Paloma', 'COCTEL', 'El trago más popular de México.', 7);
INSERT INTO receta_ingredientes (receta_id, ingrediente_id, cantidad) VALUES (9, 14, '2 oz');
INSERT INTO receta_ingredientes (receta_id, ingrediente_id, cantidad) VALUES (9, 7, '1 sobre');
INSERT INTO receta_ingredientes (receta_id, ingrediente_id, cantidad) VALUES (9, 51, '120 ml');
INSERT INTO receta_ingredientes (receta_id, ingrediente_id, cantidad) VALUES (9, 64, 'Una pizca');
INSERT INTO receta_ingredientes (receta_id, ingrediente_id, cantidad) VALUES (9, 60, '1 taza');
INSERT INTO receta_pasos (receta_id, orden, paso) VALUES (9, 0, 'Escarchar un vaso alto con sal.');
INSERT INTO receta_pasos (receta_id, orden, paso) VALUES (9, 1, 'Agregar hielo, tequila y Our Sour Pomelo.');
INSERT INTO receta_pasos (receta_id, orden, paso) VALUES (9, 2, 'Completar con soda y revolver.');

INSERT INTO recetas (id, titulo, tipo, descripcion, producto_id) VALUES (10, 'Virgin Mojito', 'MOCKTAIL', 'Todo el frescor del mojito, sin alcohol.', 5);
INSERT INTO receta_ingredientes (receta_id, ingrediente_id, cantidad) VALUES (10, 5, '1 sobre');
INSERT INTO receta_ingredientes (receta_id, ingrediente_id, cantidad) VALUES (10, 32, '8 hojas');
INSERT INTO receta_ingredientes (receta_id, ingrediente_id, cantidad) VALUES (10, 51, '200 ml');
INSERT INTO receta_ingredientes (receta_id, ingrediente_id, cantidad) VALUES (10, 60, '1 taza');
INSERT INTO receta_pasos (receta_id, orden, paso) VALUES (10, 0, 'Machacar la menta en el vaso.');
INSERT INTO receta_pasos (receta_id, orden, paso) VALUES (10, 1, 'Agregar Our Sour Mojito y hielo.');
INSERT INTO receta_pasos (receta_id, orden, paso) VALUES (10, 2, 'Completar con soda y revolver.');

INSERT INTO recetas (id, titulo, tipo, descripcion, producto_id) VALUES (11, 'Limonada de Maracuyá', 'MOCKTAIL', 'Ácida, dulce y muy refrescante.', 2);
INSERT INTO receta_ingredientes (receta_id, ingrediente_id, cantidad) VALUES (11, 2, '1 sobre');
INSERT INTO receta_ingredientes (receta_id, ingrediente_id, cantidad) VALUES (11, 51, '200 ml');
INSERT INTO receta_ingredientes (receta_id, ingrediente_id, cantidad) VALUES (11, 32, '4 hojas');
INSERT INTO receta_ingredientes (receta_id, ingrediente_id, cantidad) VALUES (11, 60, '1 taza');
INSERT INTO receta_pasos (receta_id, orden, paso) VALUES (11, 0, 'Disolver Our Sour Maracuyá en la soda.');
INSERT INTO receta_pasos (receta_id, orden, paso) VALUES (11, 1, 'Servir sobre hielo y decorar con menta.');

INSERT INTO recetas (id, titulo, tipo, descripcion, producto_id) VALUES (12, 'Mango Tonic', 'MOCKTAIL', 'Burbujeante y frutal.', 3);
INSERT INTO receta_ingredientes (receta_id, ingrediente_id, cantidad) VALUES (12, 3, '1 sobre');
INSERT INTO receta_ingredientes (receta_id, ingrediente_id, cantidad) VALUES (12, 50, '200 ml');
INSERT INTO receta_ingredientes (receta_id, ingrediente_id, cantidad) VALUES (12, 60, '1 taza');
INSERT INTO receta_pasos (receta_id, orden, paso) VALUES (12, 0, 'Agregar Our Sour Mango a un vaso con hielo.');
INSERT INTO receta_pasos (receta_id, orden, paso) VALUES (12, 1, 'Completar con agua tónica y revolver suavemente.');

INSERT INTO recetas (id, titulo, tipo, descripcion, producto_id) VALUES (13, 'Ginger Lemonade', 'MOCKTAIL', 'Mule sin alcohol con jengibre y limón.', 6);
INSERT INTO receta_ingredientes (receta_id, ingrediente_id, cantidad) VALUES (13, 6, '1 sobre');
INSERT INTO receta_ingredientes (receta_id, ingrediente_id, cantidad) VALUES (13, 52, '200 ml');
INSERT INTO receta_ingredientes (receta_id, ingrediente_id, cantidad) VALUES (13, 30, '1/2 unidad');
INSERT INTO receta_ingredientes (receta_id, ingrediente_id, cantidad) VALUES (13, 60, '1 taza');
INSERT INTO receta_pasos (receta_id, orden, paso) VALUES (13, 0, 'Agregar Our Sour Jengibre y hielo al vaso.');
INSERT INTO receta_pasos (receta_id, orden, paso) VALUES (13, 1, 'Completar con ginger ale.');
INSERT INTO receta_pasos (receta_id, orden, paso) VALUES (13, 2, 'Exprimir el limón y revolver.');

INSERT INTO recetas (id, titulo, tipo, descripcion, producto_id) VALUES (14, 'Frutilla Fizz', 'MOCKTAIL', 'Dulce, rosado y con burbujas.', 4);
INSERT INTO receta_ingredientes (receta_id, ingrediente_id, cantidad) VALUES (14, 4, '1 sobre');
INSERT INTO receta_ingredientes (receta_id, ingrediente_id, cantidad) VALUES (14, 34, '3 unidades');
INSERT INTO receta_ingredientes (receta_id, ingrediente_id, cantidad) VALUES (14, 51, '200 ml');
INSERT INTO receta_ingredientes (receta_id, ingrediente_id, cantidad) VALUES (14, 60, '1 taza');
INSERT INTO receta_pasos (receta_id, orden, paso) VALUES (14, 0, 'Machacar las frutillas en el vaso.');
INSERT INTO receta_pasos (receta_id, orden, paso) VALUES (14, 1, 'Agregar Our Sour Frutilla y hielo.');
INSERT INTO receta_pasos (receta_id, orden, paso) VALUES (14, 2, 'Completar con soda.');

INSERT INTO recetas (id, titulo, tipo, descripcion, producto_id) VALUES (15, 'Pomelo Tonic', 'MOCKTAIL', 'Cítrico y ligeramente amargo.', 7);
INSERT INTO receta_ingredientes (receta_id, ingrediente_id, cantidad) VALUES (15, 7, '1 sobre');
INSERT INTO receta_ingredientes (receta_id, ingrediente_id, cantidad) VALUES (15, 50, '200 ml');
INSERT INTO receta_ingredientes (receta_id, ingrediente_id, cantidad) VALUES (15, 60, '1 taza');
INSERT INTO receta_pasos (receta_id, orden, paso) VALUES (15, 0, 'Agregar Our Sour Pomelo a una copa con hielo.');
INSERT INTO receta_pasos (receta_id, orden, paso) VALUES (15, 1, 'Completar con agua tónica.');
