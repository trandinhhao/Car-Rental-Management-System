-- PAYMENT (không còn invoice_id)
INSERT INTO tbl_payment (payment_time, amount, payment_method, status) VALUES
('2025-01-08 10:05:00', 3600000, 'CASH', 'PAID'),
('2025-02-15 11:10:00', 6500000, 'TRANSFER', 'PAID'),
('2025-03-04 09:15:00', 3600000, 'CASH', 'PAID'),
('2025-04-18 12:05:00', 7400000, 'TRANSFER', 'PAID'),
('2025-05-23 10:10:00', 3600000, 'CASH', 'PAID');


-- INVOICE giữ payment_id
INSERT INTO tbl_invoice (issue_date, total_amount, contract_id, payment_id) VALUES
('2025-01-08 10:00:00', 3600000, 1, 1),
('2025-02-15 11:00:00', 6500000, 2, 2),
('2025-03-04 09:00:00', 3600000, 3, 3),
('2025-04-18 12:00:00', 7400000, 4, 4),
('2025-05-23 10:00:00', 3600000, 5, 5);