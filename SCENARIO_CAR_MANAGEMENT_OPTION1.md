# Kịch Bản Quản Lý Xe Ô Tô Cho Thuê - Sequence Diagram

**Hệ thống:** Quản lý xe ô tô cho thuê  
**Module:** Quản lý thông tin xe  
**View:** CarManagement.jsx  
**Controller:** CarController (gọi trực tiếp Repository)  
**Models:** Car, CarCategory  
**Repository:** CarRepository  
**Gateway:** API Gateway → Car Service  
**Pattern:** Option 1 - Controller → Repository → Database (đơn giản, không có Service layer)

---

## Tổng Hợp Các Thành Phần Cần Thiết

### 1. **Frontend (React - CarManagement.jsx)**
- **File:** `client-app/src/views/module1/CarManagement.jsx`
- **Các hàm chính:**
  - `loadCars()` - Tải danh sách tất cả xe
  - `handleSearch()` - Tìm kiếm xe theo field và value
  - `handleOpenForm(car)` - Mở form thêm/sửa
  - `validate()` - Kiểm tra dữ liệu form
  - `handleSubmit()` - Lưu thông tin xe (add/edit)
  - `handleToggleStatus(car)` - Thay đổi trạng thái xe

### 2. **API Gateway**
- **Đường dẫn:** Định tuyến requests từ client-app tới car-service
- **Base URL:** `/api/cars`

### 3. **Controller (Car Service)**
- **File:** `car-service/src/main/java/carservice/controller/CarController.java`
- **Các phương thức (gọi Repository trực tiếp):**
  - `findAll()` - GET `/api/cars` - Lấy tất cả xe
  - `search(field, value)` - GET `/api/cars/search` - Tìm kiếm xe
  - `create(car)` - POST `/api/cars` - Tạo xe mới
  - `update(id, car)` - PUT `/api/cars/{id}` - Cập nhật thông tin xe
  - `deactivate(id)` - PUT `/api/cars/{id}/deactivate` - Vô hiệu hóa xe
  - `activate(id)` - PUT `/api/cars/{id}/activate` - Kích hoạt xe

### 4. **Repository**
- **File:** `car-service/src/main/java/carservice/repository/CarRepository.java`
- **Các phương thức:**
  - `findAll()` - Lấy danh sách tất cả xe từ database
  - `search(field, value)` - Tìm kiếm xe theo điều kiện
  - `save(car)` - Lưu/cập nhật xe
  - `findById(id)` - Tìm xe theo id

### 5. **Models**
- **File:** `car-service/src/main/java/carservice/model/Car.java`
  - Các field: id, carName, licensePlate, brand, seatCount, pricePerDay, description, status, category

- **File:** `car-service/src/main/java/carservice/model/CarCategory.java`
  - Các field: id, categoryName, description

### 6. **API HTTP Methods (http.js)**
- `getJson(url, options)` - GET request
- `postJson(url, payload)` - POST request
- `putJson(url, payload)` - PUT request

### 7. **Trạng thái Xe**
- `AVAILABLE` - Sẵn sàng
- `INACTIVE` - Ngừng hoạt động

---

## Chi Tiết Kịch Bản

### **PHẦN 0: LOAD DANH SÁCH XE BAN ĐẦU (Initial Load Cars)**

1. Người dùng chọn chức năng Quản lý thông tin xe ô tô, giao diện CarManagement.jsx được load.

2. CarManagement.jsx gọi hàm `loadCars()` để tải danh sách xe.

3. Hàm `loadCars()` gọi hàm `getJson("/api/cars")` để lấy danh sách tất cả xe từ API Gateway.

4. API Gateway nhận request GET /api/cars và định tuyến tới CarController của car-service.

5. CarController thực hiện phương thức `findAll()`.

6. Phương thức `findAll()` gọi `CarRepository.findAll()` để lấy danh sách xe từ database.

7. CarRepository thực hiện truy vấn SELECT * FROM tblCar để lấy danh sách tất cả xe.

8. CarRepository xây dựng từng Car entity từ kết quả query (gán id, carName, licensePlate, brand, seatCount, pricePerDay, description, status, category).

9. CarRepository tạo List<Car> bao gồm tất cả các Car entity và trả về CarController.

10. CarController nhận danh sách List<Car>, xây dựng Response object.

11. CarController gửi Response (danh sách Car) về cho hàm `getJson()` của CarManagement.jsx.

12. Hàm `getJson()` nhận kết quả, chuyển về cho hàm `loadCars()`.

13. Hàm `loadCars()` gọi hàm `mapCarRow()` để biến đổi từng Car trong danh sách (bổ sung categoryName, chuyển đổi pricePerDay thành Number).

14. Hàm `mapCarRow()` trả danh sách Car được biến đổi về cho hàm `loadCars()`.

15. Hàm `loadCars()` cập nhật state `setCars()` với danh sách xe đã tải, setLoading(false).

16. React re-render giao diện CarManagement.jsx, hiển thị danh sách tất cả xe ô tô trong bảng cho người dùng.

---

### **PHẦN 1: TÌM KIẾM XE (Search Cars)**

17. Người dùng chọn trường tìm kiếm (carId, carName, licensePlate, brand, categoryId, seatCount, status) từ dropdown và nhập từ khóa, click button "Tìm kiếm".

18. Giao diện CarManagement.jsx gọi hàm `handleSearch()`.

19. Hàm `handleSearch()` kiểm tra tính hợp lệ của từ khóa tìm kiếm: nếu rỗng thì gọi `loadCars()`, nếu không rỗng gọi hàm `getJson("/api/cars/search", { searchParams: { field: searchField, value: searchValue.trim() } })`.

20. API Gateway nhận request GET /api/cars/search?field={field}&value={value} và định tuyến tới CarController.

21. CarController thực hiện phương thức `search(field, value)`.

22. Phương thức `search()` gọi `CarRepository.search(field, value)` để tìm kiếm xe theo điều kiện.

23. CarRepository xây dựng câu query với WHERE clause dựa trên field và value (VD: WHERE carName LIKE '%keyword%').

24. CarRepository thực hiện truy vấn SELECT từ database để lấy danh sách xe phù hợp.

25. CarRepository xây dựng từng Car entity từ kết quả query và tạo List<Car>.

26. CarRepository trả List<Car> về CarController.

27. CarController nhận danh sách List<Car>, xây dựng Response object.

28. CarController gửi Response (danh sách Car tìm được) về cho hàm `getJson()` của CarManagement.jsx.

29. Hàm `getJson()` nhận kết quả, chuyển về cho hàm `handleSearch()`.

30. Hàm `handleSearch()` gọi hàm `mapCarRow()` để biến đổi dữ liệu từng Car.

31. Hàm `mapCarRow()` trả danh sách Car được biến đổi về cho hàm `handleSearch()`.

32. Hàm `handleSearch()` cập nhật state `setCars()` với danh sách xe kết quả tìm kiếm, setLoading(false).

33. React re-render giao diện CarManagement.jsx hiển thị kết quả tìm kiếm cho người dùng.

---

### **PHẦN 2: THÊM XE MỚI (Add New Car)**

34. Người dùng click button "Thêm mới", CarManagement.jsx gọi hàm `handleOpenForm(null)`.

35. Hàm `handleOpenForm(null)` reset formData và setSelectedCar(null).

36. CarManagement.jsx hiển thị form thêm mới xe với các field bắt buộc.

37. Người dùng điền đầy đủ các field bắt buộc trong form và click button "Lưu thông tin".

38. Giao diện CarManagement.jsx gọi hàm `validate()` để kiểm tra tính hợp lệ.

39. Hàm `validate()` kiểm tra các field bắt buộc (carName, licensePlate, brand, categoryId, seatCount, pricePerDay). Nếu lỗi return false, nếu hợp lệ return true.

40. Hàm `handleSubmit()` khởi tạo payload object chứa thông tin xe.

41. Hàm `handleSubmit()` kiểm tra selectedCar là null (add mode), gọi hàm `postJson("/api/cars", payload)`.

42. API Gateway nhận request POST /api/cars và định tuyến tới CarController.

43. CarController thực hiện phương thức `create(car)` nhận Car entity từ request.

44. Phương thức `create()` gọi `CarRepository.save(car)` để lưu xe mới.

45. CarRepository nhận Car entity, thực hiện INSERT INTO tblCar (carName, licensePlate, brand, seatCount, pricePerDay, description, status, categoryId) VALUES (...).

46. Database sinh ra id tự động và trả về.

47. CarRepository tạo Car entity với id vừa sinh, trả lại CarController.

48. CarController nhận Car đã lưu, xây dựng Response object.

49. CarController gửi Response (Car entity với id) về hàm `postJson()` của CarManagement.jsx.

50. Hàm `postJson()` nhận kết quả thành công, trả về hàm `handleSubmit()`.

51. Hàm `handleSubmit()` hiển thị alert "Đã thêm thành công", setOpenForm(false) đóng form.

52. Hàm `handleSubmit()` gọi hàm `loadCars()` để reload danh sách xe.

53. Hàm `loadCars()` gọi `getJson("/api/cars")`.

54. API Gateway định tuyến request tới CarController, phương thức `findAll()`.

55. CarController thực hiện phương thức `findAll()`.

56. Phương thức `findAll()` gọi `CarRepository.findAll()`.

57. CarRepository thực hiện query SELECT * FROM tblCar lấy danh sách từ database.

58. CarRepository xây dựng List<Car> từ kết quả query và trả về CarController.

59. CarController nhận danh sách List<Car>, xây dựng Response object.

60. CarController gửi Response danh sách Car về CarManagement.jsx.

61. Hàm `loadCars()` nhận kết quả, gọi `mapCarRow()` để biến đổi dữ liệu.

62. Hàm `mapCarRow()` trả danh sách Car được biến đổi về `loadCars()`.

63. Hàm `loadCars()` cập nhật state `setCars()` với danh sách xe mới.

64. React re-render hiển thị danh sách xe (bao gồm xe vừa thêm).

---

### **PHẦN 3: CHỈNH SỬA THÔNG TIN XE (Edit Car)**

65. Người dùng click button "Chỉnh sửa" tại một dòng xe, CarManagement.jsx gọi hàm `handleOpenForm(car)`.

66. Hàm `handleOpenForm(car)` gán dữ liệu xe vào formData và setSelectedCar(car).

67. CarManagement.jsx hiển thị form chỉnh sửa với dữ liệu xe hiện tại.

68. Người dùng chỉnh sửa các field mong muốn và click "Lưu thông tin".

69. CarManagement.jsx gọi hàm `validate()` để kiểm tra dữ liệu.

70. Hàm `validate()` kiểm tra các field bắt buộc, return true/false.

71. Hàm `handleSubmit()` khởi tạo payload object.

72. Hàm `handleSubmit()` kiểm tra selectedCar không null (edit mode), gọi `putJson(`/api/cars/${selectedCar.id}`, payload)`.

73. API Gateway nhận request PUT /api/cars/{id} và định tuyến tới CarController.

74. CarController thực hiện phương thức `update(id, car)` nhận Car entity từ request.

75. Phương thức `update()` gọi `CarRepository.findById(id)` để lấy xe cũ.

76. CarRepository thực hiện query SELECT * FROM tblCar WHERE id = ?.

77. CarRepository xây dựng Car entity từ kết quả query, trả lại.

78. Phương thức `update()` gán các giá trị mới từ request vào Car entity (setCarName, setLicensePlate, setBrand, setSeatCount, setPricePerDay, setDescription, setCategory).

79. Phương thức `update()` gọi `CarRepository.save(car)` để lưu thay đổi.

80. CarRepository thực hiện UPDATE tblCar SET carName = ?, licensePlate = ?, ... WHERE id = ?.

81. CarRepository trả Car entity đã cập nhật lại CarController.

82. CarController nhận Car đã cập nhật, xây dựng Response object.

83. CarController gửi Response (Car entity) về hàm `putJson()`.

84. Hàm `putJson()` nhận kết quả, trả về hàm `handleSubmit()`.

85. Hàm `handleSubmit()` hiển thị alert "Lưu thành công", setOpenForm(false) đóng form.

86. Hàm `handleSubmit()` gọi hàm `loadCars()` để reload danh sách.

87. Hàm `loadCars()` → `getJson("/api/cars")` → API Gateway → CarController.findAll().

88. CarController thực hiện phương thức `findAll()`.

89. Phương thức `findAll()` gọi `CarRepository.findAll()`.

90. CarRepository thực hiện query SELECT * FROM tblCar.

91. CarRepository xây dựng List<Car> từ kết quả query và trả về CarController.

92. CarController nhận List<Car>, xây dựng Response object.

93. CarController gửi Response danh sách Car về CarManagement.jsx.

94. Hàm `loadCars()` nhận kết quả, gọi `mapCarRow()` để biến đổi dữ liệu.

95. Hàm `mapCarRow()` trả danh sách Car được biến đổi về `loadCars()`.

96. Hàm `loadCars()` cập nhật state `setCars()`.

97. React re-render hiển thị danh sách xe đã cập nhật (bao gồm xe vừa chỉnh sửa).

---

### **PHẦN 4: THAY ĐỔI TRẠNG THÁI LẦN 1 - VÔ HIỆU HÓA XE (Deactivate Car)**

98. Người dùng click button "Ngừng hoạt động" tại một dòng xe status "AVAILABLE", CarManagement.jsx gọi hàm `handleToggleStatus(car)`.

99. Hàm `handleToggleStatus(car)` kiểm tra status === "AVAILABLE", hiển thị confirm dialog.

100. Người dùng click "OK" để xác nhận.

101. Hàm `handleToggleStatus(car)` gọi `putJson(`/api/cars/${car.id}/deactivate`)`.

102. API Gateway nhận request PUT /api/cars/{id}/deactivate và định tuyến tới CarController.

103. CarController thực hiện phương thức `deactivate(id)`.

104. Phương thức `deactivate()` gọi `CarRepository.findById(id)` để lấy xe.

105. CarRepository thực hiện query SELECT * FROM tblCar WHERE id = ?.

106. CarRepository xây dựng Car entity từ kết quả query.

107. Phương thức `deactivate()` gán status = "INACTIVE" vào Car entity.

108. Phương thức `deactivate()` gọi `CarRepository.save(car)` để lưu thay đổi.

109. CarRepository thực hiện UPDATE tblCar SET status = 'INACTIVE' WHERE id = ?.

110. CarRepository trả Car entity đã cập nhật lại CarController.

111. CarController nhận Car đã vô hiệu hóa, xây dựng Response object.

112. CarController gửi Response (Car entity) về hàm `putJson()`.

113. Hàm `putJson()` nhận kết quả, trả về hàm `handleToggleStatus()`.

114. Hàm `handleToggleStatus()` gọi hàm `loadCars()`.

115. Hàm `loadCars()` → `getJson("/api/cars")` → API Gateway → CarController.findAll().

116. CarController thực hiện phương thức `findAll()`.

117. Phương thức `findAll()` gọi `CarRepository.findAll()`.

118. CarRepository thực hiện query SELECT * FROM tblCar.

119. CarRepository xây dựng List<Car> từ kết quả query (bao gồm xe vừa vô hiệu hóa status = 'INACTIVE').

120. CarRepository trả List<Car> về CarController.

121. CarController nhận danh sách, xây dựng Response object.

122. CarController gửi Response danh sách Car về CarManagement.jsx.

123. Hàm `loadCars()` nhận kết quả, gọi `mapCarRow()` để biến đổi dữ liệu.

124. Hàm `mapCarRow()` trả danh sách Car được biến đổi về `loadCars()`.

125. Hàm `loadCars()` cập nhật state `setCars()`.

126. React re-render, xe vừa vô hiệu hóa hiển thị status "Ngừng HĐ" (INACTIVE) với badge đỏ, button thay đổi thành "Kích hoạt".

---

### **PHẦN 5: THAY ĐỔI TRẠNG THÁI LẦN 2 - KÍCH HOẠT LẠI XE (Activate Car)**

127. Người dùng click button "Kích hoạt" tại một dòng xe status "INACTIVE", CarManagement.jsx gọi hàm `handleToggleStatus(car)`.

128. Hàm `handleToggleStatus(car)` kiểm tra status !== "AVAILABLE", hiển thị confirm dialog.

129. Người dùng click "OK" để xác nhận.

130. Hàm `handleToggleStatus(car)` gọi `putJson(`/api/cars/${car.id}/activate`)`.

131. API Gateway nhận request PUT /api/cars/{id}/activate và định tuyến tới CarController.

132. CarController thực hiện phương thức `activate(id)`.

133. Phương thức `activate()` gọi `CarRepository.findById(id)` để lấy xe.

134. CarRepository thực hiện query SELECT * FROM tblCar WHERE id = ?.

135. CarRepository xây dựng Car entity từ kết quả query.

136. Phương thức `activate()` gán status = "AVAILABLE" vào Car entity.

137. Phương thức `activate()` gọi `CarRepository.save(car)` để lưu thay đổi.

138. CarRepository thực hiện UPDATE tblCar SET status = 'AVAILABLE' WHERE id = ?.

139. CarRepository trả Car entity đã cập nhật lại CarController.

140. CarController nhận Car đã kích hoạt, xây dựng Response object.

141. CarController gửi Response (Car entity) về hàm `putJson()`.

142. Hàm `putJson()` nhận kết quả, trả về hàm `handleToggleStatus()`.

143. Hàm `handleToggleStatus()` gọi hàm `loadCars()`.

144. Hàm `loadCars()` → `getJson("/api/cars")` → API Gateway → CarController.findAll().

145. CarController thực hiện phương thức `findAll()`.

146. Phương thức `findAll()` gọi `CarRepository.findAll()`.

147. CarRepository thực hiện query SELECT * FROM tblCar.

148. CarRepository xây dựng List<Car> từ kết quả query (bao gồm xe vừa kích hoạt status = 'AVAILABLE').

149. CarRepository trả List<Car> về CarController.

150. CarController nhận danh sách, xây dựng Response object.

151. CarController gửi Response danh sách Car về CarManagement.jsx.

152. Hàm `loadCars()` nhận kết quả, gọi `mapCarRow()` để biến đổi dữ liệu.

153. Hàm `mapCarRow()` trả danh sách Car được biến đổi về `loadCars()`.

154. Hàm `loadCars()` cập nhật state `setCars()`.

155. React re-render, xe vừa kích hoạt hiển thị status "Sẵn sàng" (AVAILABLE) với badge xanh, button thay đổi thành "Ngừng hoạt động".

---

## Tóm Tắt Luồng Dữ Liệu

| Thao Tác | Endpoint | Method | Luồng Xử Lý | Kết Quả |
|---------|----------|--------|-----------|---------|
| Load danh sách | `/api/cars` | GET | Controller → Repository.findAll() → Database | Danh sách Car |
| Tìm kiếm xe | `/api/cars/search?field={field}&value={value}` | GET | Controller → Repository.search() → Database | Danh sách Car tìm được |
| Thêm xe mới | `/api/cars` | POST | Controller → Repository.save() → Database | Car (có id) |
| Sửa xe | `/api/cars/{id}` | PUT | Controller → Repository.findById() + save() → Database | Car (đã update) |
| Vô hiệu hóa | `/api/cars/{id}/deactivate` | PUT | Controller → Repository.findById() + save() → Database | Car (status=INACTIVE) |
| Kích hoạt | `/api/cars/{id}/activate` | PUT | Controller → Repository.findById() + save() → Database | Car (status=AVAILABLE) |

---

## Kiến Trúc Spring MVC (Option 1)

```
┌─────────────────────────────────────────────────────────────┐
│ Frontend (React / CarManagement.jsx)                         │
│ - loadCars(), handleSearch(), handleSubmit(), etc.           │
└───────────────────────┬─────────────────────────────────────┘
                        │ HTTP Request (GET/POST/PUT)
                        ▼
┌─────────────────────────────────────────────────────────────┐
│ API Gateway                                                  │
│ - Định tuyến `/api/cars*` tới car-service                   │
└───────────────────────┬─────────────────────────────────────┘
                        │ Request forwarding
                        ▼
┌─────────────────────────────────────────────────────────────┐
│ CarController (Spring MVC)                                   │
│ - findAll(), search(), create(), update(), deactivate()     │
│ - Nhận request → gọi Repository → trả Response              │
└───────────────────────┬─────────────────────────────────────┘
                        │ Method call
                        ▼
┌─────────────────────────────────────────────────────────────┐
│ CarRepository (Spring Data)                                  │
│ - findAll(), search(), save(), findById()                   │
│ - Tạo Car entity → thực hiện query → trả về                │
└───────────────────────┬─────────────────────────────────────┘
                        │ SQL Query
                        ▼
┌─────────────────────────────────────────────────────────────┐
│ Database (MySQL / PostgreSQL)                                │
│ - tblCar, tblCarCategory                                    │
│ - SELECT, INSERT, UPDATE, DELETE operations                 │
└─────────────────────────────────────────────────────────────┘
```

**Lưu ý:** 
- ✅ **Pattern (Option 1):** CarController → CarRepository → Database (Đơn giản, không có Model layer initia tại Controller)
- ✅ **CarController:** Nhận request, gọi Repository, trả Response
- ✅ **CarRepository:** Thực hiện query, tạo/cập nhật Car entity, trả về Controller
- ✅ **Không có Service layer** - Logic đơn giản, chỉ CRUD cơ bản
- ✅ **6 Phần kịch bản chi tiết** với **155 bước** tổng cộng:
  - Phần 0: Load danh sách (16 bước)
  - Phần 1: Tìm kiếm (17 bước)
  - Phần 2: Thêm xe (31 bước)
  - Phần 3: Sửa xe (33 bước)
  - Phần 4: Vô hiệu hóa (29 bước)
  - Phần 5: Kích hoạt (29 bước)
- ✅ **Repository tạo Entity:** Repository tạo Car entity từ kết quả query → Controller chỉ cần trả Response
- ✅ **Tập trung vào API calls** - Chỉ include những bước gọi đến backend/gateway
- ✅ Tất cả các phương thức API sử dụng HTTP standard (GET, POST, PUT)
- ✅ Danh sách xe được map qua `mapCarRow()` trước khi hiển thị
- ✅ Luồng data: User → View → Gateway → Controller → Repository → Database
