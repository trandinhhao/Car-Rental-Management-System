INSERT INTO tbl_car_category (category_name, description) VALUES
('Sedan', 'Xe sedan 4 cửa'),
('SUV', 'Xe thể thao đa dụng'),
('Hatchback', 'Xe hatchback nhỏ gọn'),
('MPV', 'Xe đa dụng gia đình');

INSERT INTO tbl_car (car_name, license_plate, price_per_day, brand, seat_count, description, status, category_id) VALUES
('Toyota Camry 2024', '51A-123.45', 1200000, 'Toyota', 5, 'Xe sedan cao cấp', 'AVAILABLE', 1),
('Honda CR-V 2024', '51A-678.90', 1500000, 'Honda', 7, 'SUV 7 chỗ rộng rãi', 'AVAILABLE', 2),
('Mazda 3 2023', '51A-111.22', 900000, 'Mazda', 5, 'Xe nhỏ gọn tiết kiệm', 'AVAILABLE', 3),
('Toyota Innova 2024', '51A-333.44', 1100000, 'Toyota', 8, 'MPV gia đình', 'INACTIVE', 4),
('Hyundai Tucson 2024', '51A-555.66', 1300000, 'Hyundai', 5, 'SUV thể thao', 'AVAILABLE', 2),
('Kia Carnival 2024', '51A-777.88', 1600000, 'Kia', 8, 'MPV cao cấp', 'AVAILABLE', 4);
