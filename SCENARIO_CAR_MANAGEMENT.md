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

- **File:** `car-service/src/main/java/carservice/controller/CarCategoryController.java`
- **Các phương thức (gọi Service):**
  - `findAll()` - GET `/api/car-categories` - Lấy tất cả dòng xe
  - `create(category)` - POST `/api/car-categories` - Tạo dòng xe mới

### 4. **Service Layer (Car Category)**
- **File:** `car-service/src/main/java/carservice/controller/service/CarCategoryService.java`
- **Các phương thức:**
  - `findAll()` - Gọi Repository.findAll()
  - `create(category)` - Gọi Repository.save()

### 5. **Repository**
- **File:** `car-service/src/main/java/carservice/repository/CarRepository.java`
- **Các phương thức:**
  - `findAll()` - Lấy danh sách tất cả xe từ database
  - `search(field, value)` - Tìm kiếm xe theo điều kiện
  - `save(car)` - Lưu/cập nhật xe
  - `findById(id)` - Tìm xe theo id

- **File:** `car-service/src/main/java/carservice/repository/CarCategoryRepository.java`
- **Các phương thức:**
  - `findAll()` - Lấy danh sách tất cả dòng xe từ database
  - `save(category)` - Lưu/cập nhật dòng xe

### 6. **Models**
- **File:** `car-service/src/main/java/carservice/model/Car.java`
  - Các field: id, carName, licensePlate, brand, seatCount, pricePerDay, description, status, category

- **File:** `car-service/src/main/java/carservice/model/CarCategory.java`
  - Các field: id, categoryName, description, cars

### 7. **API HTTP Methods (http.js)**
- `getJson(url, options)` - GET request
- `postJson(url, payload)` - POST request
- `putJson(url, payload)` - PUT request

### 8. **Trạng thái Xe**
- `AVAILABLE` - Sẵn sàng
- `INACTIVE` - Ngừng hoạt động

---

## Chi Tiết Kịch Bản

### **PHẦN 0: LOAD DANH SÁCH XE BAN ĐẦU (Initial Load Cars)**

1. Người dùng chọn chức năng Quản lý thông tin xe ô tô, giao diện CarManagement.jsx được load.

2. CarManagement.jsx gọi hàm `loadCars()` để tải danh sách xe.

3. Hàm `loadCars()` gọi tới car-service thông qua API Gateway để lấy danh sách tất cả xe.

4. API Gateway nhận request GET /api/cars và định tuyến tới CarController của car-service.

5. CarController thực hiện phương thức `findAll()`.

6. Phương thức `findAll()` gọi `CarRepository.findAll()` để lấy danh sách xe từ database.

7. CarRepository thực hiện phương thức findAll()

8. phương thức findAll() gọi lớp Car để đóng gói danh sách thông tin.

9. Lớp Car đóng gói thông tin từng Car entity.

10. Lớp Car trả kết quả lại cho phương thức findAll()

11. CarRepository trả List<Car> về CarController.

12. CarController gửi danh sách Car về cho gateway.

13. Gateway trả lại thông tin cho CarManagement.jsx.

14. React re-render giao diện CarManagement.jsx, hiển thị danh sách tất cả xe ô tô trong bảng cho người dùng.

---

### **PHẦN 1: TÌM KIẾM XE (Search Cars)**

15. Người dùng chọn trường tìm kiếm (carId, carName, licensePlate, brand, categoryId, seatCount, status) từ dropdown và nhập từ khóa, click button "Tìm kiếm".

16. Giao diện CarManagement.jsx gọi hàm `handleSearch()`.

17. Hàm `handleSearch()` kiểm tra tính hợp lệ của từ khóa tìm kiếm: nếu rỗng thì gọi `loadCars()`, nếu không rỗng gọi hàm API Gateway để tìm kiếm.

18. API Gateway nhận request GET /api/cars/search?field={field}&value={value} và định tuyến tới CarController.

19. CarController thực hiện phương thức `search(field, value)`.

20. Phương thức `search()` gọi `CarRepository.search(field, value)` để tìm kiếm xe theo điều kiện.

21. CarRepository thực hiện phương thức search(field, value)

22. phương thức search(field, value) gọi lớp Car để đóng gói danh sách thông tin.

23. Lớp Car đóng gói thông tin từng Car entity.

24. Lớp Car trả kết quả lại cho phương thức search()

25. CarRepository trả List<Car> về CarController.

26. CarController gửi danh sách Car về cho gateway.

27. Gateway trả lại thông tin cho CarManagement.jsx.

28. React re-render giao diện CarManagement.jsx hiển thị kết quả tìm kiếm cho người dùng.

---

### **PHẦN 2: THÊM XE MỚI (Add New Car)**

29. Người dùng click button "Thêm mới", CarManagement.jsx gọi hàm `handleOpenForm(null)`.

30. Hàm `handleOpenForm(null)` reset formData và setSelectedCar(null).

31. CarManagement.jsx hiển thị form thêm mới xe với các field bắt buộc.

32. Người dùng điền đầy đủ các field bắt buộc trong form và click button "Lưu thông tin".

33. Giao diện CarManagement.jsx gọi hàm `validate()` để kiểm tra tính hợp lệ.

34. Hàm `validate()` kiểm tra các field bắt buộc (carName, licensePlate, brand, categoryId, seatCount, pricePerDay). Nếu lỗi return false, nếu hợp lệ return true.

35. Hàm `handleSubmit()` khởi tạo payload object chứa thông tin xe.

36. Hàm `handleSubmit()` kiểm tra selectedCar là null (add mode), gọi hàm `postJson("/api/cars", payload)`.

37. API Gateway nhận request POST /api/cars và định tuyến tới CarController.

38. CarController thực hiện phương thức `create(@RequestBody Car car)`.

39. Phương thức `create()` thực hiện các phương thức setter và đóng gói dữ liệu.

40. Phương thức `create()` gọi `CarRepository.save(car)` để lưu xe.

41. CarRepository thực hiện phương thức save(car)

42. phương thức save(car) gọi lớp Car để đóng gói thông tin.

43. Lớp Car đóng gói thông tin thực thể.

44. Lớp Car trả kết quả lại cho phương thức save()

45. CarRepository trả đối tượng Car về cho CarController.

46. CarController gửi danh sách Car về cho gateway.

47. Gateway trả lại thông tin cho CarManagement.jsx.

48. Hàm `handleSubmit()` hiển thị alert "Đã thêm thành công", setOpenForm(false) đóng form.

49. Hàm `handleSubmit()` gọi hàm `loadCars()` để reload danh sách xe.

50. CarManagement.jsx gọi tới car-service thông qua API Gateway để lấy danh sách tất cả xe.

51. API Gateway định tuyến request tới CarController, phương phức `findAll()`.

52. CarController thực hiện phương thức `findAll()`.

53. Phương thức `findAll()` gọi `CarRepository.findAll()` để lấy danh sách xe từ database.

54. CarRepository thực hiện phương thức findAll()

55. phương thức findAll() gọi lớp Car để đóng gói danh sách thông tin.

56. Lớp Car đóng gói thông tin từng Car entity.

57. Lớp Car trả kết quả lại cho phương thức findAll()

58. CarRepository trả List<Car> về CarController.

59. CarController gửi danh sách Car về cho gateway.

60. Gateway trả lại thông tin cho CarManagement.jsx.

61. React re-render hiển thị danh sách xe mới (bao gồm xe vừa thêm).

---

### **PHẦN 3: CHỈNH SỬA THÔNG TIN XE (Edit Car)**

62. Người dùng click button "Chỉnh sửa" tại một dòng xe, CarManagement.jsx gọi hàm `handleOpenForm(car)`.

63. Hàm `handleOpenForm(car)` gán dữ liệu xe vào formData và setSelectedCar(car).

64. CarManagement.jsx hiển thị form chỉnh sửa với dữ liệu xe hiện tại.

65. Người dùng chỉnh sửa các field mong muốn và click "Lưu thông tin".

66. CarManagement.jsx gọi hàm `validate()` để kiểm tra dữ liệu.

67. Hàm `validate()` kiểm tra các field bắt buộc, return true/false.

68. Hàm `handleSubmit()` kiểm tra selectedCar không null (edit mode), khởi tạo payload và gọi hàm `putJson(`/api/cars/${selectedCar.id}`, payload)`.

69. API Gateway nhận request PUT /api/cars/{id} và định tuyến tới CarController.

70. CarController thực hiện phương thức `update(@PathVariable Integer id, @RequestBody Car car)`.

71. Phương thức `update()` gọi `CarRepository.findById(id)` để tìm xe.

72. CarRepository thực hiện phương thức findById(id)

73. phương thức findById(id) gọi lớp Car để đóng gói thông tin.

74. Lớp Car đóng gói thông tin thực thể.

75. Lớp Car trả kết quả lại cho phương thức findById()

76. Phương thức `update()` gọi các phương thức setter để cập nhật dữ liệu.

77. Phương thức `update()` gọi `CarRepository.save(car)` để lưu thay đổi.

78. CarRepository thực hiện phương thức save(car)

79. phương thức save(car) gọi lớp Car để đóng gói thông tin cập nhật.

80. Lớp Car đóng gói thông tin thực thể.

81. Lớp Car trả kết quả lại cho phương thức save()

82. CarRepository trả đối tượng Car đã cập nhật về cho CarController.

83. CarController gửi danh sách Car về cho gateway.

84. Gateway trả lại thông tin cho CarManagement.jsx.

85. Hàm `handleSubmit()` hiển thị alert "Lưu thành công", setOpenForm(false) đóng form, gọi hàm `loadCars()`.

86. CarManagement.jsx gọi tới car-service thông qua API Gateway để lấy danh sách tất cả xe.

87. API Gateway định tuyến request tới CarController, phương thức `findAll()`.

88. CarController thực hiện phương thức `findAll()`.

89. Phương thức `findAll()` gọi `CarRepository.findAll()` để lấy danh sách xe từ database.

90. CarRepository thực hiện phương thức findAll()

91. phương thức findAll() gọi lớp Car để đóng gói danh sách thông tin.

92. Lớp Car đóng gói thông tin từng Car entity.

93. Lớp Car trả kết quả lại cho phương thức findAll()

94. CarRepository trả List<Car> về CarController.

95. CarController gửi danh sách Car về cho gateway.

96. Gateway trả lại thông tin cho CarManagement.jsx.

97. React re-render hiển thị danh sách xe đã cập nhật (bao gồm xe vừa chỉnh sửa).

---

### **PHẦN 4: THAY ĐỔI TRẠNG THÁI LẦN 1 - VÔ HIỆU HÓA XE (Deactivate Car)**

98. Người dùng click button "Ngừng hoạt động" tại một dòng xe status "AVAILABLE", CarManagement.jsx gọi hàm `handleToggleStatus(car)`.

99. Hàm `handleToggleStatus(car)` kiểm tra status === "AVAILABLE", hiển thị confirm dialog.

100. Người dùng click "OK" để xác nhận.

101. Hàn `handleToggleStatus(car)` gọi hàm `putJson(`/api/cars/${car.id}/deactivate`)`.

102. API Gateway nhận request PUT /api/cars/{id}/deactivate và định tuyến tới CarController.

103. CarController thực hiện phương thức `deactivate(@PathVariable Integer id)`.

104. Phương thức `deactivate()` gọi `CarRepository.findById(id)` để tìm xe.

105. CarRepository thực hiện phương thức findById(id)

106. phương thức findById(id) gọi lớp Car để đóng gói thông tin.

107. Lớp Car đóng gói thông tin thực thể.

108. Lớp Car trả kết quả lại cho phương thức findById()

109. Phương thức `deactivate()` gọi phương thức setter để cập nhật trạng thái.

110. Phương thức `deactivate()` gọi `CarRepository.save(car)` để lưu thay đổi.

111. CarRepository thực hiện phương thức save(car)

112. phương thức save(car) gọi lớp Car để đóng gói thông tin cập nhật.

113. Lớp Car đóng gói thông tin thực thể.

114. Lớp Car trả kết quả lại cho phương thức save()

115. CarRepository trả đối tượng Car về cho CarController.

116. CarController gửi danh sách Car về cho gateway.

117. Gateway trả lại thông tin cho CarManagement.jsx.

118. Hàm `handleToggleStatus()` gọi hàn `loadCars()`.

119. CarManagement.jsx gọi tới car-service thông qua API Gateway để lấy danh sách tất cả xe.

120. API Gateway định tuyến request tới CarController, phương thức `findAll()`.

121. CarController thực hiện phương thức `findAll()`.

122. Phương thức `findAll()` gọi `CarRepository.findAll()` để lấy danh sách xe từ database.

123. CarRepository thực hiện phương thức findAll()

124. phương thức findAll() gọi lớp Car để đóng gói danh sách thông tin.

125. Lớp Car đóng gói thông tin từng Car entity.

126. Lớp Car trả kết quả lại cho phương thức findAll()

127. CarRepository trả List<Car> về CarController.

128. CarController gửi danh sách Car về cho gateway.

129. Gateway trả lại thông tin cho CarManagement.jsx.

130. React re-render, xe vừa vô hiệu hóa hiển thị status "Ngừng HĐ" (INACTIVE) với badge đỏ, button thay đổi thành "Kích hoạt".

---

### **PHẦN 5: THAY ĐỔI TRẠNG THÁI LẦN 2 - KÍCH HOẠT LẠI XE (Activate Car)**

131. Người dùng click button "Kích hoạt" tại một dòng xe status "INACTIVE", CarManagement.jsx gọi hàn `handleToggleStatus(car)`.

132. Hàm `handleToggleStatus(car)` kiểm tra status !== "AVAILABLE", hiển thị confirm dialog.

133. Người dùng click "OK" để xác nhận.

134. Hàm `handleToggleStatus(car)` gọi hàm `putJson(`/api/cars/${car.id}/activate`)`.

135. API Gateway nhận request PUT /api/cars/{id}/activate và định tuyến tới CarController.

136. CarController thực hiện phương thức `activate(@PathVariable Integer id)`.

137. Phương thức `activate()` gọi `CarRepository.findById(id)` để tìm xe.

138. CarRepository thực hiện phương thức findById(id)

139. phương thức findById(id) gọi lớp Car để đóng gói thông tin.

140. Lớp Car đóng gói thông tin thực thể.

141. Lớp Car trả kết quả lại cho phương thức findById()

142. Phương thức `activate()` gọi phương thức setter để cập nhật trạng thái.

143. Phương thức `activate()` gọi `CarRepository.save(car)` để lưu thay đổi.

144. CarRepository thực hiện phương thức save(car)

145. phương thức save(car) gọi lớp Car để đóng gói thông tin cập nhật.

146. Lớp Car đóng gói thông tin thực thể.

147. Lớp Car trả kết quả lại cho phương thức save()

148. CarRepository trả đối tượng Car về cho CarController.

149. CarController gửi danh sách Car về cho gateway.

150. Gateway trả lại thông tin cho CarManagement.jsx.

151. Hàm `handleToggleStatus()` gọi hàn `loadCars()`.

152. CarManagement.jsx gọi tới car-service thông qua API Gateway để lấy danh sách tất cả xe.

153. API Gateway định tuyến request tới CarController, phương thức `findAll()`.

154. CarController thực hiện phương thức `findAll()`.

155. Phương thức `findAll()` gọi `CarRepository.findAll()` để lấy danh sách xe từ database.

156. CarRepository thực hiện phương thức findAll()

157. phương thức findAll() gọi lớp Car để đóng gói danh sách thông tin.

158. Lớp Car đóng gói thông tin từng Car entity.

159. Lớp Car trả kết quả lại cho phương thức findAll()

160. CarRepository trả List<Car> về CarController.

161. CarController gửi danh sách Car về cho gateway.

162. Gateway trả lại thông tin cho CarManagement.jsx.

163. React re-render, xe vừa kích hoạt hiển thị status "Sẵn sàng" (AVAILABLE) với badge xanh, button thay đổi thành "Ngừng hoạt động".

---

### **PHẦN 6: THÊM MỚI DÒNG XE (Add New Car Category)**

164. Tại giao diện chính của nhân viên Quản lý (sau khi đăng nhập), nhân viên click chọn chức năng "Thêm mới dòng xe".

165. Màn hình (giao diện CarManagement.jsx) hiển thị các ô: tên dòng xe, mô tả.

166. Nhân viên nhập đầy đủ thông tin dòng xe.

167. Nhân viên nhấn nút "Lưu thông tin".

168. Giao diện CarManagement.jsx gọi lớp CarCategoryController (thông qua API Gateway) yêu cầu thêm mới dòng xe.

169. Lớp CarCategoryController gọi hàm create().

170. Hàm create() gọi lớp CarCategoryService yêu cầu tạo dòng xe.

171. Lớp CarCategoryService gọi hàm create().

172. Hàm create() (của Service) gọi lớp CarCategory để đóng gói thông tin.

173. Lớp CarCategory đóng gói thông tin thực thể.

174. Lớp CarCategory trả kết quả về cho hàm create() của Service.

175. Hàm create() (của Service) gọi lớp CarCategoryRepository yêu cầu lưu dòng xe.

176. Lớp CarCategoryRepository gọi hàm save().

177. Hàm save() gọi lớp CarCategory để đóng gói thông tin lưu.

178. Lớp CarCategory đóng gói thông tin thực thể.

179. Lớp CarCategory trả kết quả lại cho hàm save().

180. Hàm save() trả kết quả lại cho lớp CarCategoryService.

181. Lớp CarCategoryService trả kết quả lại cho lớp CarCategoryController.

182. Lớp CarCategoryController thông qua API Gateway trả kết quả về cho giao diện CarManagement.jsx.

183. Giao diện CarManagement.jsx hiển thị thông báo hệ thống "Đã thêm thành công".

184. Nhân viên click OK của thông báo.

185. Giao diện CarManagement.jsx (sau khi đóng form) hiển thị giao diện danh sách.

---

---

## Tóm Tắt Luồng Dữ Liệu

| Thao Tác | Endpoint | Method | Luồng Xử Lý | Kết Quả |
|---------|----------|--------|-----------|---------|
| Load danh sách | `/api/cars` | GET | Controller → Car Model → Repository.findAll() | Danh sách Car |
| Tìm kiếm xe | `/api/cars/search?field={field}&value={value}` | GET | Controller → Car Model → Repository.search() | Danh sách Car tìm được |
| Thêm xe mới | `/api/cars` | POST | Controller → Car Model (setter) → Repository.save() | Car (có id) |
| Sửa xe | `/api/cars/{id}` | PUT | Controller → Car Model → Repository.findById() → setter → Repository.save() | Car (đã update) |
| Vô hiệu hóa | `/api/cars/{id}/deactivate` | PUT | Controller → Car Model → Repository.findById() → setStatus("INACTIVE") → Repository.save() | Car (status=INACTIVE) |
| Kích hoạt | `/api/cars/{id}/activate` | PUT | Controller → Car Model → Repository.findById() → setStatus("AVAILABLE") → Repository.save() | Car (status=AVAILABLE) |
| Load danh sách dòng xe | `/api/car-categories` | GET | Controller → Service → Repository.findAll() | Danh sách CarCategory |
| Thêm dòng xe mới | `/api/car-categories` | POST | Controller → Service → CarCategory Model (setter) → Repository.save() | CarCategory (có id) |

---

## Các Trạng Thái Trong Sequence Diagram

```
Actors:
- User (Người dùng)
- CarManagement.jsx (Frontend View)
- API Gateway (Định tuyến request)
- CarController (Backend Controller)
- Car Model (Đối tượng xe - setter/getter)
- CarRepository (Repository - query database)
- CarCategory Model (Đối tượng dòng xe)

Luồng dữ liệu:
User → CarManagement.jsx → API Gateway → CarController → Car Model → CarRepository ↔ Database
```

**Lưu ý:** 
- ✅ **Pattern:** 
  - **Car:** CarController → Car Model → CarRepository (không có Service layer)
  - **CarCategory:** CarCategoryController → CarCategoryService → CarCategory Model → CarCategoryRepository (có Service layer)
- ✅ **Model:** Khởi tạo object, gọi setter/getter để đóng gói dữ liệu
- ✅ **Repository:** Thực hiện query, INSERT, UPDATE, DELETE vào database
- ✅ **7 Phần kịch bản chi tiết** với **185 bước** tổng cộng:
  - Phần 0: Load danh sách xe (14 bước)
  - Phần 1: Tìm kiếm xe (14 bước)
  - Phần 2: Thêm xe mới (24 bước)
  - Phần 3: Chỉnh sửa xe (34 bước)
  - Phần 4: Vô hiệu hóa xe (33 bước)
  - Phần 5: Kích hoạt xe (33 bước)
  - Phần 6: Thêm dòng xe mới (22 bước)
- ✅ **Consistency:** Entity wrapping ở mỗi Repository call, flow data rõ ràng
- ✅ **Tập trung vào API calls** - Chỉ include những bước gọi đến backend/gateway
- ✅ Tất cả các phương thức API sử dụng HTTP standard (GET, POST, PUT)
- ✅ Danh sách xe được map qua `mapCarRow()` trước khi hiển thị
- ✅ Luồng data: User → View → Gateway → Controller → Service(nếu có) → Model → Repository → Database
