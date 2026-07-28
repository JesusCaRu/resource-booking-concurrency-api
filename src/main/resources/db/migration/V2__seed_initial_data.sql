-- V2__seed_initial_data.sql: Initial seed data
-- Password for all seed users is 'password123' (Valid BCrypt hash)

INSERT INTO users (email, password, full_name, role) VALUES
('admin@booking.com', '$2a$10$ifvl2toBQ0K/OSpB2yy48eyDVsIeNoc/8ueHAjQF8wh9u/B8DHfHW', 'Administrator System', 'ROLE_ADMIN'),
('user@booking.com', '$2a$10$ifvl2toBQ0K/OSpB2yy48eyDVsIeNoc/8ueHAjQF8wh9u/B8DHfHW', 'John Doe User', 'ROLE_USER');

INSERT INTO resources (name, description, capacity, location, active, version) VALUES
('Sala Olympus', 'Sala de reuniones ejecutiva equipada con videoconferencia y proyector 4K', 12, 'Planta 3 - Modulo A', true, 0),
('Sala Nexus', 'Espacio colaborativo con pizarra interactiva y capacidad flexible', 8, 'Planta 2 - Modulo B', true, 0),
('Auditorio Central', 'Espacio para conferencias y presentaciones globales de la compañía', 50, 'Planta 1 - Hall Principal', true, 0);
