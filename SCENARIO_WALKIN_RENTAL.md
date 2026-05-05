# KỊCH BẢN VÀ LUỒNG XỬ LÝ: MODULE THUÊ XE TẠI CHỖ & GIAO XE

## A. Xử lý đơn khách hàng đã đặt xe online và tạo hợp đồng

Xử lý hiển thị danh sách đơn đặt xe chờ xử lý
1. Tại giao diện ứng dụng, người dùng click chọn chức năng "Xử lý đơn đặt xe online".
2. Trang OnlineBookingList.jsx gọi hàm loadPendingBookings().
3. Hàm loadPendingBookings() gọi ApiGateway yêu cầu tải danh sách.
4. ApiGateway định tuyến yêu cầu tới lớp OnlineBookingController.
5. Lớp OnlineBookingController gọi hàm findByStatus('PENDING').
6. Hàm findByStatus('PENDING') gọi lớp OnlineBookingRepository yêu cầu tìm danh sách.
7. Lớp OnlineBookingRepository gọi hàm findByStatus('PENDING').
8. Hàm findByStatus('PENDING') gọi lớp OnlineBooking để đóng gói thông tin.
9. Lớp OnlineBooking đóng gói thông tin thực thể.
10. Lớp OnlineBooking trả kết quả lại cho lớp OnlineBookingRepository.
11. Lớp OnlineBookingRepository trả kết quả lại cho lớp OnlineBookingController.
12. Lớp OnlineBookingController trả kết quả lại cho ApiGateway.
13. ApiGateway trả kết quả lại cho trang OnlineBookingList.jsx.
14. Trang OnlineBookingList.jsx hiển thị danh sách cho người dùng.

Tìm kiếm đơn đặt xe
15. Người dùng điền thông tin vào ô tìm kiếm (số điện thoại) và click nút "Tìm kiếm".
16. Trang OnlineBookingList.jsx gọi hàm handleSearch().
17. Hàm handleSearch() gọi ApiGateway yêu cầu tìm kiếm.
18. ApiGateway định tuyến yêu cầu tới lớp OnlineBookingController.
19. Lớp OnlineBookingController gọi hàm search(value).
20. Hàm search(value) gọi lớp OnlineBookingRepository yêu cầu tìm kiếm.
21. Lớp OnlineBookingRepository gọi hàm search(value).
22. Hàm search(value) gọi lớp OnlineBooking để đóng gói thông tin.
23. Lớp OnlineBooking đóng gói thông tin thực thể.
24. Lớp OnlineBooking trả kết quả lại cho lớp OnlineBookingRepository.
25. Lớp OnlineBookingRepository trả kết quả lại cho lớp OnlineBookingController.
26. Lớp OnlineBookingController trả kết quả lại cho ApiGateway.
27. ApiGateway trả kết quả lại cho trang OnlineBookingList.jsx.
28. Trang OnlineBookingList.jsx hiển thị kết quả cho người dùng.

Xem chi tiết đơn đặt và bắt đầu tạo hợp đồng
29. Người dùng click "Xem chi tiết" tại dòng đơn đặt đã chọn.
30. Trang OnlineBookingList.jsx gọi hàm renderDetail().
31. Hàm renderDetail() gọi ApiGateway yêu cầu tải chi tiết đơn đặt.
32. ApiGateway định tuyến yêu cầu tới lớp OnlineBookingController.
33. Lớp OnlineBookingController gọi hàm findById(id).
34. Hàm findById(id) gọi lớp OnlineBookingRepository yêu cầu tìm đơn đặt theo ID.
35. Lớp OnlineBookingRepository gọi hàm findById(id).
36. Hàm findById(id) gọi lớp OnlineBooking để đóng gói thông tin.
37. Lớp OnlineBooking đóng gói thông tin thực thể.
38. Lớp OnlineBooking trả kết quả lại cho lớp OnlineBookingRepository.
39. Lớp OnlineBookingRepository trả kết quả lại cho lớp OnlineBookingController.
40. Lớp OnlineBookingController trả kết quả lại cho ApiGateway.
41. ApiGateway trả kết quả lại cho trang OnlineBookingList.jsx.
42. Trang OnlineBookingList.jsx hiển thị chi tiết form và các xe khách đã chọn.

Tạo hợp đồng
43. Người dùng click button "Tạo hợp đồng từ đơn đặt".
44. Trang hiển thị form lập hợp đồng.
45. Người dùng điền thông tin tài sản đảm bảo, tiền cọc và click "Xác nhận hợp đồng".
46. Trang OnlineBookingList.jsx gọi hàm validate() yêu cầu kiểm tra dữ liệu.
47. Trang OnlineBookingList.jsx gọi hàm handleSubmitContract().
48. Hàm handleSubmitContract() gọi ApiGateway yêu cầu lưu thông tin hợp đồng.
49. ApiGateway định tuyến yêu cầu tới lớp ContractController.
50. Lớp ContractController gọi hàm createContract(contract).
51. Hàm createContract(contract) gọi CustomerClient yêu cầu kiểm tra thông tin khách hàng.
52. CustomerClient xác nhận và trả kết quả cho lớp ContractController.
53. Lớp ContractController gọi lớp CollateralRepository yêu cầu lưu tài sản đảm bảo.
54. Lớp CollateralRepository gọi hàm save(collateral).
55. Hàm save(collateral) gọi lớp Collateral để đóng gói thông tin.
56. Lớp Collateral đóng gói thông tin thực thể.
57. Lớp Collateral trả kết quả lại cho lớp CollateralRepository.
58. Lớp CollateralRepository trả kết quả lại cho lớp ContractController.
59. Lớp ContractController gọi lớp ContractRepository yêu cầu lưu hợp đồng chính.
60. Lớp ContractRepository gọi hàm save(contract).
61. Hàm save(contract) gọi lớp Contract để đóng gói thông tin.
62. Lớp Contract đóng gói thông thực thể.
63. Lớp Contract trả kết quả lại cho lớp ContractRepository.
64. Lớp ContractRepository trả kết quả lại cho lớp ContractController.
65. Lớp ContractController trả kết quả lại cho ApiGateway.
66. ApiGateway trả kết quả lại cho trang OnlineBookingList.jsx.
67. Trang OnlineBookingList.jsx thông báo tạo hợp đồng thành công cho người dùng.

## B. Xử lý khách hàng thuê xe tại chỗ và tạo hợp đồng

Tìm kiếm xe rảnh và trống lịch
68. Người dùng click chọn chức năng "Thuê xe tại chỗ".
69. Trang WalkInRental.jsx hiển thị giao diện tìm kiếm xe rảnh.
70. Người dùng điền khoảng thời gian, các tiêu chí và click "Tìm kiếm xe rảnh".
71. Trang WalkInRental.jsx gọi hàm handleSearchAvailableCars().
72. Hàm handleSearchAvailableCars() gọi ApiGateway yêu cầu tìm kiếm xe.
73. ApiGateway định tuyến yêu cầu tới lớp ContractController.
74. Lớp ContractController gọi hàm checkCarAvailability().
75. Hàm checkCarAvailability() gọi CarClient yêu cầu tìm xe trống lịch khả dụng.
76. CarClient truy vấn xe trống lịch và trả kết quả danh sách cho lớp ContractController.
77. Lớp ContractController trả kết quả lại cho ApiGateway.
78. ApiGateway trả kết quả lại cho trang WalkInRental.jsx.
79. Trang WalkInRental.jsx hiển thị danh sách kết quả xe trống lịch cho người dùng.
80. Người dùng click "Chọn xe" đối với chiếc xe mong muốn trong danh sách.

Tạo mới khách hàng
81. Màn hình chuyển vào trang ContractForm.jsx để tạo hợp đồng.
82. Người dùng chọn mục và click button "Thêm mới khách hàng".
83. Trang ContractForm.jsx hiển thị form khách hàng.
84. Người dùng nhập đầy đủ thông tin và click "Lưu khách hàng".
85. Trang ContractForm.jsx gọi hàm validateCustomer().
86. Trang ContractForm.jsx gọi hàm handleSubmitCustomer().
87. Hàm handleSubmitCustomer() gọi ApiGateway yêu cầu lưu thông tin khách.
88. ApiGateway định tuyến yêu cầu tới lớp ContractController.
89. Lớp ContractController gọi hàm createCustomer().
90. Hàm createCustomer() gọi CustomerClient yêu cầu tạo mới khách hàng sang service con.
91. CustomerClient trả kết quả lưu thành công lại cho lớp ContractController.
92. Lớp ContractController trả kết quả lại cho ApiGateway.
93. ApiGateway trả kết quả lại cho trang ContractForm.jsx.
94. Trang ContractForm.jsx thông báo lưu khách hàng thành công và cập nhật form.

Khách hàng tạo hợp đồng trực tiếp
95. Người dùng hoàn thiện thông tin tài sản đảm bảo, tiền cọc và click button "Xác nhận hợp đồng".
96. Trang ContractForm.jsx gọi hàm validate().
97. Trang ContractForm.jsx gọi hàm handleSubmitContract().
98. Hàm handleSubmitContract() gọi ApiGateway yêu cầu lưu thông tin hợp đồng.
99. ApiGateway định tuyến yêu cầu tới lớp ContractController.
100. Lớp ContractController gọi hàm createContract(contract).
101. Hàm createContract(contract) gọi lớp CollateralRepository yêu cầu lưu tài sản đảm bảo.
102. Lớp CollateralRepository gọi hàm save(collateral).
103. Hàm save(collateral) gọi lớp Collateral để đóng gói thông tin.
104. Lớp Collateral đóng gói thông tin thực thể.
105. Lớp Collateral trả kết quả lại cho lớp CollateralRepository.
106. Lớp CollateralRepository trả kết quả lại cho lớp ContractController.
107. Lớp ContractController gọi lớp ContractRepository yêu cầu lưu thông tin hợp đồng.
108. Lớp ContractRepository gọi hàm save(contract).
109. Hàm save(contract) gọi lớp Contract để đóng gói thông tin.
110. Lớp Contract đóng gói thông tin thực thể.
111. Lớp Contract trả kết quả lại cho lớp ContractRepository.
112. Lớp ContractRepository trả kết quả lại cho lớp ContractController.
113. Lớp ContractController gọi BillingPaymentClient yêu cầu khởi tạo giao dịch thanh toán tiền cọc.
114. BillingPaymentClient xử lý thanh toán và trả kết quả lại cho lớp ContractController.
115. Lớp ContractController trả kết quả lại cho ApiGateway.
116. ApiGateway trả kết quả lại cho trang ContractForm.jsx.
117. Trang ContractForm.jsx thông báo tạo hợp đồng thành công cho người dùng.

## C. Nhân viên thực hiện giao xe cho khách nhận xe

Tìm kiếm hợp đồng để giao xe
118. Người dùng click chọn chức năng "Giao xe".
119. Trang CarDelivery.jsx hiển thị màn hình nhập thông tin tìm kiếm.
120. Người dùng nhập phần mã hợp đồng và click "Kiểm tra".
121. Trang CarDelivery.jsx gọi hàm loadContract(id).
122. Hàm loadContract(id) gọi ApiGateway yêu cầu tìm hợp đồng.
123. ApiGateway định tuyến yêu cầu tới lớp ContractController.
124. Lớp ContractController gọi hàm findById(id).
125. Hàm findById(id) gọi lớp ContractRepository yêu cầu tìm theo mã.
126. Lớp ContractRepository gọi hàm findById(id).
127. Hàm findById(id) gọi lớp Contract để đóng gói thông tin.
128. Lớp Contract đóng gói thông tin thực thể.
129. Lớp Contract trả kết quả lại cho lớp ContractRepository.
130. Lớp ContractRepository trả kết quả lại cho lớp ContractController.
131. Lớp ContractController trả kết quả lại cho ApiGateway.
132. ApiGateway trả kết quả lại cho trang CarDelivery.jsx.
133. Trang CarDelivery.jsx hiển thị thông tin trả về của hợp đồng và danh sách xe tương ứng.

Lập biên bản giao nhận xe
134. Người dùng click "Lập biên bản giao nhận xe" tại một dòng xe bất kỳ.
135. Trang CarDelivery.jsx gọi hàm handleOpenDeliveryForm(carId).
136. Hàm handleOpenDeliveryForm(carId) hiển thị form tình trạng xe.
137. Người dùng cùng khách hàng đánh giá thực tế xe.
138. Người dùng nhập thông tin (mức xăng, số km) và click "Xác nhận biên bản".
139. Trang CarDelivery.jsx gọi hàm validate() yêu cầu kiểm tra dữ liệu đầu vào.
140. Trang CarDelivery.jsx gọi hàm handleSubmitDeliveryReport().
141. Hàm handleSubmitDeliveryReport() gọi ApiGateway yêu cầu lưu dữ liệu biên bản lúc giao.
142. ApiGateway định tuyến yêu cầu tới lớp ContractController.
143. Lớp ContractController gọi hàm createDeliveryReport(report).
144. Hàm createDeliveryReport(report) gọi lớp CarConditionReportRepository yêu cầu lưu thông tin này.
145. Lớp CarConditionReportRepository gọi hàm save(report).
146. Hàm save(report) gọi lớp CarConditionReport để đóng gói thông tin.
147. Lớp CarConditionReport đóng gói thông tin thực thể.
148. Lớp CarConditionReport trả kết quả lại cho lớp CarConditionReportRepository.
149. Lớp CarConditionReportRepository trả kết quả lại cho lớp ContractController.
150. Lớp ContractController gọi lớp ContractRepository yêu cầu cập nhật hợp đồng.
151. Lớp ContractRepository gọi hàm save(contract).
152. Hàm save(contract) gọi lớp Contract để đóng gói thông tin.
153. Lớp Contract đóng gói thông tin thực thể.
154. Lớp Contract trả kết quả lại cho lớp ContractRepository.
155. Lớp ContractRepository trả kết quả lại cho lớp ContractController.
156. Lớp ContractController gọi CarClient yêu cầu cập nhật trạng thái của chiếc xe hiện tại thành "Đã Giao".
157. CarClient xử lý hoàn thành, trả kết quả thành công cho lớp ContractController.
158. Lớp ContractController trả kết quả lại cho ApiGateway.
159. ApiGateway trả kết quả lại cho trang CarDelivery.jsx.
160. Trang CarDelivery.jsx hiển thị trạng thái "Đã Giao" và thông báo hoàn tất đến với người dùng.