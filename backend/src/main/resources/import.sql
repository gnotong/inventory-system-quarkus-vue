-- This file allow to write SQL commands that will be emitted in test and dev.
-- The commands are commented as their support depends of the database

INSERT INTO category(id, label, description) VALUES (1, 'Electronics', 'Electronic components and boards');
INSERT INTO category(id, label, description) VALUES (2, 'Mechanics', 'Mechanical parts and hardware');
INSERT INTO category(id, label, description) VALUES (3, 'Consumables', 'Solder, flux, adhesives');
ALTER SEQUENCE category_SEQ RESTART WITH 4;

INSERT INTO component(id, name, reference, quantity, category_id) VALUES ('11111111-1111-1111-1111-111111111111', 'Arduino Uno R3', 'ARD-UNO-R3', 15, 1);
INSERT INTO component(id, name, reference, quantity, category_id) VALUES ('22222222-2222-2222-2222-222222222222', 'Resistor 10k Ohm', 'RES-10K-1/4W', 500, 1);
INSERT INTO component(id, name, reference, quantity, category_id) VALUES ('33333333-3333-3333-3333-333333333333', 'M3x10mm Screw', 'SCR-M3-10', 1000, 2);
INSERT INTO component(id, name, reference, quantity, category_id) VALUES ('44444444-4444-4444-4444-444444444444', 'Solder Wire 0.8mm', 'SLD-08-PB', 3, 3);
INSERT INTO component(id, name, reference, quantity, category_id) VALUES ('55555555-5555-5555-5555-555555555555', 'Stepper Motor NEMA 17', 'MOT-N17', 0, 2);