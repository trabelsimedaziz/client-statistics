-- Test data. Ids are generated in the order of the rows: 1, 2, 3...

-- 1 = TND, 2 = EUR
INSERT INTO currency (code, minor_units) VALUES
('TND', 3),
('EUR', 2);

-- 1 = Computers, 2 = Printing, 3 = Accessories, 4 = Phones
INSERT INTO category (name) VALUES
('Computers'),
('Printing and scanning'),
('Accessories'),
('Phones');

-- 1 = Sami, 2 = Karim, 3 = Nour (no invoice), 4 = Omar, 5 = Leila
INSERT INTO client (name, email) VALUES
('Sami Ben Ali', 'sami@example.com'),
('Karim Jlassi', 'karim@example.com'),
('Nour Hamdi', 'nour@example.com'),
('Omar Gharbi', 'omar@example.com'),
('Leila Trabelsi', 'leila@example.com');

-- 1 = PC, 2 = Printer, 3 = Scanner, 4 = Mouse, 5 = Smartphone
INSERT INTO product (designation, category_id, currency_id, unit_price, stock_quantity) VALUES
('PC', 1, 1, 1500.000, 12),
('Printer', 2, 1, 680.000, 7),
('Scanner', 2, 1, 400.000, 4),
('Mouse', 3, 1, 50.000, 60),
('Smartphone', 4, 1, 1200.000, 9);

INSERT INTO invoice (number, issued_on, client_id, currency_id) VALUES
('F-001', '2026-10-05', 1, 1),
('F-002', '2026-11-15', 1, 2),
('F-003', '2026-12-10', 1, 1),
('F-004', '2026-09-12', 5, 1),
('F-005', '2026-10-20', 5, 1),
('F-006', '2026-12-01', 5, 2),
('F-007', '2026-11-03', 2, 1),
('F-008', '2026-11-28', 2, 1),
('F-009', '2026-12-15', 4, 2);

INSERT INTO invoice_line (invoice_id, product_id, quantity, unit_price) VALUES
(1, 1, 2, 1500.000),
(1, 4, 2, 50.000),
(2, 2, 1, 200.000),
(2, 4, 4, 15.000),
(3, 3, 1, 400.000),
(4, 5, 1, 1200.000),
(4, 4, 1, 50.000),
(5, 1, 1, 1500.000),
(6, 5, 2, 350.000),
(7, 1, 5, 1450.000),
(8, 3, 3, 400.000),
(9, 2, 1, 200.500);

-- F-003 and F-007 have no payment. F-002 and F-005 are partially paid.
INSERT INTO payment (invoice_id, paid_on, amount) VALUES
(1, '2026-10-05', 2000.000),
(1, '2026-10-25', 1100.000),
(2, '2026-11-20', 100.000),
(4, '2026-09-12', 1250.000),
(5, '2026-11-02', 500.000),
(6, '2026-12-01', 700.000),
(8, '2026-12-05', 1200.000),
(9, '2026-12-15', 200.500);
