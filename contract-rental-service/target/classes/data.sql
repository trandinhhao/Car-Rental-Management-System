-- Hợp đồng hoàn tất (cho thống kê Module 3)
INSERT INTO tbl_contract (created_date, status, deposit_amount, estimated_total_amount, customer_id, user_id, online_booking_id) VALUES
('2025-01-03 09:00:00', 'COMPLETED', 2000000, 3600000, 1, 2, NULL),
('2025-02-08 10:00:00', 'COMPLETED', 3000000, 6500000, 3, 2, NULL),
('2025-03-01 08:30:00', 'COMPLETED', 1500000, 3600000, 4, 2, NULL),
('2025-04-10 11:00:00', 'COMPLETED', 4000000, 7400000, 5, 2, NULL),
('2025-05-18 09:30:00', 'COMPLETED', 2000000, 3600000, 1, 2, NULL);

INSERT INTO tbl_contract_detail (expected_pickup_date, expected_return_date, price_per_day, planned_days, planned_amount, car_id, contract_id) VALUES
('2025-01-05', '2025-01-08', 1200000, 3, 3600000, 1, 1),
('2025-02-10', '2025-02-15', 1300000, 5, 6500000, 5, 2),
('2025-03-01', '2025-03-04', 1200000, 3, 3600000, 1, 3),
('2025-04-12', '2025-04-18', 1200000, 6, 7200000, 1, 4),
('2025-05-20', '2025-05-23', 1200000, 3, 3600000, 1, 5);

INSERT INTO tbl_rental (actual_pickup_date_time, actual_return_date_time, total_days, total_amount, status, car_id, contract_detail_id) VALUES
('2025-01-05 08:00:00', '2025-01-08 08:00:00', 3, 3600000, 'COMPLETED', 1, 1),
('2025-02-10 09:00:00', '2025-02-15 09:00:00', 5, 6500000, 'COMPLETED', 5, 2),
('2025-03-01 08:30:00', '2025-03-04 08:30:00', 3, 3600000, 'COMPLETED', 1, 3),
('2025-04-12 10:00:00', '2025-04-18 10:00:00', 6, 7400000, 'COMPLETED', 1, 4),
('2025-05-20 09:00:00', '2025-05-23 09:00:00', 3, 3600000, 'COMPLETED', 1, 5);

-- Biên bản giao xe
INSERT INTO tbl_car_condition_report (report_type, fuel_level, current_km, exterior_condition, interior_condition, note, rental_id) VALUES
('DELIVERY', 'FULL', 15000, 'Tốt, không trầy xước', 'Sạch sẽ', NULL, 1),
('DELIVERY', 'FULL', 8000, 'Tốt', 'Tốt', NULL, 2),
('DELIVERY', '3/4', 18500, 'Tốt', 'Tốt', NULL, 3),
('DELIVERY', 'FULL', 21000, 'Có vết xước nhỏ cánh cửa trái', 'Tốt', 'Đã ghi nhận vết xước cũ', 4),
('DELIVERY', 'FULL', 24500, 'Tốt', 'Tốt', NULL, 5);

-- Khoản phạt
INSERT INTO tbl_penalty (reason, amount, rental_id) VALUES
('Trả xe trễ 2 giờ', 500000, 2),
('Trầy xước ngoại thất', 200000, 4);
