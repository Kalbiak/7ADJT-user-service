-- Médicos
INSERT INTO users (type, name, document, email, phone, specialty, notes) VALUES
('DOCTOR','Dra. Ana Cardoso','CRM-12345','ana.cardoso@clinic.local','+55 11 90000-0001','Clínico Geral','Atende adultos e idosos'),
('DOCTOR','Dr. Bruno Vieira','CRM-67890','bruno.vieira@clinic.local','+55 11 90000-0002','Pediatria','Plantão noturno');

-- Enfermeiros
INSERT INTO users (type, name, document, email, phone, specialty, notes) VALUES
('NURSE','Enf. Carla Nunes','COREN-111','carla.nunes@clinic.local','+55 11 90000-0003','Enfermagem','Sala de procedimentos'),
('NURSE','Enf. Diego Ramos','COREN-222','diego.ramos@clinic.local','+55 11 90000-0004','Enfermagem','Pronto atendimento');

-- Pacientes
INSERT INTO users (type, name, document, email, phone, birth_date) VALUES
('PATIENT','João Silva','12345678900','joao.silva@mail.com','+55 11 91111-1111','1989-04-15'),
('PATIENT','Maria Souza','11122233344','maria.souza@mail.com','+55 11 92222-2222','1995-09-30');

-- Admin
INSERT INTO users (type, name, document, email) VALUES
('ADMIN','Administrador','ADM-001','admin@clinic.local');
