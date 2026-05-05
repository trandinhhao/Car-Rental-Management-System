# KỊCH BẢN VÀ LUỒNG XỬ LÝ: MODULE THỐNG KÊ (THỐNG KÊ DÒNG XE THEO DOANH THU)

## A. Xem thống kê tổng quan các dòng xe

1. Tại giao diện chính của nhân viên Quản lý (sau khi đăng nhập), nhân viên click chọn chức năng "Xem báo cáo thống kê".
2. Giao diện chính gọi giao diện ReportsMenu.jsx.
3. Giao diện ReportsMenu.jsx hiện ra gồm có chức năng: Thống kê khách hàng theo doanh thu, Thống kê dòng xe theo doanh thu, Thống kê đối tác theo doanh thu, Thống kê doanh thu theo tháng/quý/năm.
4. Nhân viên chọn mục "Thống kê dòng xe theo doanh thu".
5. Giao diện ReportsMenu.jsx gọi giao diện CategoryRevenueStats.jsx.
6. Giao diện CategoryRevenueStats.jsx hiện ra bộ lọc thời gian: Từ ngày – Đến ngày và nút chức năng "Thống kê".
7. Nhân viên chọn khoảng thời gian cần xem (từ ngày, đến ngày) và nhấn nút "Thống kê".
8. Giao diện CategoryRevenueStats.jsx gọi API Gateway yêu cầu lấy thống kê tổng quan dòng xe.
9. API Gateway gửi lớp CarStatsController yêu cầu tổng hợp thông tin các hạng xe.
10. Lớp CarStatsController gọi hàm getCategoryStats().
11. Hàm getCategoryStats() gọi lớp CarStatsService yêu cầu lấy danh sách.
12. Lớp CarStatsService gọi hàm getCategoryStats().
13. Hàm getCategoryStats() gọi lớp ContractRentalClient yêu cầu lấy số liệu doanh thu các xe từ dịch vụ khác.
14. Lớp ContractRentalClient gửi API thông qua API Gateway tới hệ thống hợp đồng.
15. API Gateway gửi lớp ContractController yêu cầu thống kê.
16. Lớp ContractController gọi hàm getRentalStatsByCar().
17. Hàm getRentalStatsByCar() gọi lớp ContractRentalService yêu cầu tổng hợp dữ liệu.
18. Lớp ContractRentalService gọi hàm getRentalStatsForCars().
19. Hàm getRentalStatsForCars() gọi lớp RentalRepository yêu cầu truy vấn danh sách hợp đồng.
20. Lớp RentalRepository gọi hàm findCompletedInRange().
21. Hàm findCompletedInRange() gọi lớp Rental để đóng gói thông tin hợp đồng sau khi khách đã trả (doanh thu, tiền phạt).
22. Lớp Rental đóng gói thông tin thực thể.
23. Lớp Rental trả kết quả lại cho hàm findCompletedInRange().
24. Hàm findCompletedInRange() trả mảng dữ liệu thô lại cho lớp ContractRentalService.
25. Lớp ContractRentalService tính toán tổng hợp mảng số liệu thống kê.
26. Lớp ContractRentalService lặp qua các mã xe và gọi CarClient yêu cầu tìm tên xe, biển số.
27. CarClient truy xuất và trả lại thông tin tên xe về cho lớp ContractRentalService.
28. Lớp ContractRentalService trả mảng danh sách hoàn chỉnh lại cho hàm getRentalStatsByCar() của lớp ContractController.
29. Hàm getRentalStatsByCar() trả kết quả mảng thông tin cho lớp ContractRentalClient.
30. Lớp ContractRentalClient trả kết quả mảng các xe lại cho hàm getCategoryStats() (thuộc CarStatsService).
31. Hàm getCategoryStats() gọi lớp CarCategoryService yêu cầu lấy danh sách dòng xe hiện hành để nhóm chúng lại.
32. Lớp CarCategoryService gọi hàm findAll().
33. Hàm findAll() gọi lớp CarCategoryRepository yêu cầu tìm tất cả dòng xe.
34. Lớp CarCategoryRepository gọi hàm findAll().
35. Hàm findAll() (của Repository) gọi lớp CarCategory để đóng gói thông tin.
36. Lớp CarCategory đóng gói thông tin thực thể.
37. Lớp CarCategory trả kết quả lại cho hàm findAll() (của Repo).
38. Hàm findAll() trả kết quả các hạng dòng xe lại cho lớp CarCategoryService.
39. Lớp CarCategoryService trả kết quả danh sách lại cho hàm getCategoryStats() (thuộc CarStatsService).
40. Hàm getCategoryStats() thực hiện khớp doanh thu của mỗi xe vào đúng phân khúc hạng xe, tính ra tổng lượt thuê, tổng số ngày và doanh thu toàn khối cho từng dòng.
41. Hàm getCategoryStats() sắp xếp mảng kết quả theo tổng doanh thu giảm dần rồi trả danh sách lại cho hàm getCategoryStats() của lớp CarStatsController.
42. Hàm getCategoryStats() trả kết quả lại cho giao diện CategoryRevenueStats.jsx thông qua API Gateway.
43. Giao diện CategoryRevenueStats.jsx hiển thị kết quả là một bảng các dòng xe (Mã dòng xe, Tên, Tổng lượt thuê, Tổng ngày, Đầu doanh thu, kèm nút "Xem chi tiết các xe").

## B. Xem thống kê chi tiết các xe thuộc một dòng xe cụ thể

1. Tại bảng danh sách dòng xe, nhân viên chọn "Xem chi tiết các xe" tại một dòng xe.
2. Giao diện CategoryRevenueStats.jsx gọi giao diện CategoryCarDetail.jsx (truyền mã dòng xe).
3. Giao diện CategoryCarDetail.jsx gọi API Gateway yêu cầu chi tiết thống kê riêng cho các xe thuộc phân nhóm dòng đó.
4. API Gateway chuyển hướng yêu cầu tới lớp CarStatsController.
5. Lớp CarStatsController gọi hàm getCarStatsByCategory().
6. Hàm getCarStatsByCategory() gọi lớp CarStatsService yêu cầu tìm số liệu.
7. Lớp CarStatsService gọi hàm getCarStatsByCategory().
8. Hàm getCarStatsByCategory() gọi lớp ContractRentalClient gửi truy vấn theo tham số mã categoryId.
9. Lớp ContractRentalClient gọi lớp ContractController thông qua API Gateway.
10. Lớp ContractController nhận yêu cầu và gọi hàm getRentalStatsByCategory().
11. Hàm getRentalStatsByCategory() gọi lớp ContractRentalService tính doanh thu.
12. Lớp ContractRentalService gọi hàm getRentalStatsForCategory().
13. Hàm getRentalStatsForCategory() gọi CarClient yêu cầu tìm danh sách xe nằm trong danh mục categoryId này.
14. CarClient trả lại cấu trúc mảng xe (kèm mã id xe, tên, thông tin xe).
15. Lớp ContractRentalService gọi lớp RentalRepository yêu cầu quét các hợp đồng dựa trên danh sách Id xe đó.
16. Lớp RentalRepository gọi hàm findCompletedInRangeForCarIds().
17. Hàm findCompletedInRangeForCarIds() gọi lớp Rental để đóng gói tổng số liệu hợp đồng.
18. Lớp Rental đóng gói thông tin.
19. Lớp Rental trả kết quả bảng mảng lại cho lớp RentalRepository.
20. Lớp RentalRepository trả hệ số mảng dữ liệu lại cho lớp ContractRentalService.
21. Lớp ContractRentalService sắp xếp giảm dần doanh số cho từng xe và trả về hàm getRentalStatsByCategory() của lớp ContractController.
22. Hàm getRentalStatsByCategory() trả kết quả xuống lại cho lớp ContractRentalClient.
23. Lớp ContractRentalClient trả bảng dữ liệu cho hàm getCarStatsByCategory() (lớp CarStatsService).
24. Hàm getCarStatsByCategory() trả kết quả cho lớp CarStatsController.
25. Lớp CarStatsController trả mảng dữ liệu về lại cho giao diện CategoryCarDetail.jsx thông qua API Gateway.
26. Giao diện CategoryCarDetail.jsx hiển thị danh sách chi tiết các xe tương ứng dòng đó (Mã xe, Tên xe, Biển số, Tổng lượt thuê, Tổng ngày thuê, Tổng doanh thu). Mỗi xe có nút chức năng "Xem lịch sử thuê".

## C. Xem lịch sử thuê của một chiếc xe cụ thể

1. Tại bảng chi tiết xe thống kê, nhân viên nhấn chức năng "Xem lịch sử thuê" tại một dòng xe.
2. Giao diện CategoryCarDetail.jsx gọi giao diện CarRentalHistory.jsx.
3. Giao diện CarRentalHistory.jsx tự động gọi API Gateway yêu cầu toàn bộ lịch sử thuê của xe được chỉ định.
4. API Gateway gửi lớp CarStatsController yêu cầu lịch sử xe hiện tại.
5. Lớp CarStatsController gọi hàm getCarRentalHistory().
6. Hàm getCarRentalHistory() gọi lớp CarStatsService truy xuất lịch sử.
7. Lớp CarStatsService gọi hàm getCarRentalHistory().
8. Hàm getCarRentalHistory() gọi lớp ContractRentalClient lấy dữ liệu từ Backend hợp đồng.
9. Lớp ContractRentalClient yêu cầu lớp ContractController qua API Gateway.
10. Lớp ContractController gọi hàm getRentalHistoryByCar().
11. Hàm getRentalHistoryByCar() gọi lớp ContractRentalService trích xuất chi tiết hợp đồng đã trả dứt điểm xe.
12. Lớp ContractRentalService gọi hàm getRentalHistoryByCar().
13. Hàm getRentalHistoryByCar() gọi lớp RentalRepository yêu cầu tìm các hợp đồng.
14. Lớp RentalRepository gọi hàm findCompletedByCarInRange().
15. Hàm findCompletedByCarInRange() gọi lớp Rental để móc nối danh sách hợp đồng (ngày thuê thực tế, lợi nhuận, tiền phạt, thông tin chi tiết).
16. Lớp Rental đóng gói thông tin.
17. Lớp Rental trả kết quả lại cho lớp RentalRepository.
18. Lớp RentalRepository trả kết quả lại cho hàm getRentalHistoryByCar().
19. Hàm getRentalHistoryByCar() thực thi lấy các chi tiết ràng buộc (ví dụ lấy mã hợp đồng gốc) và trả mảng về cho lớp ContractController.
20. Lớp ContractController trả mảng danh sách lịch sử về cho ContractRentalClient.
21. Lớp ContractRentalClient trả mảng dữ liệu về cho hàm getCarRentalHistory() của CarStatsService hiện hành.
22. Hàm getCarRentalHistory() trả kết quả thông bộ về CarStatsController.
23. Lớp CarStatsController trả dữ liệu cho cho giao diện CarRentalHistory.jsx thông qua định tuyến API Gateway.
24. Giao diện CarRentalHistory.jsx tiếp tục gọi một lược API Gateway yêu cầu lấy toàn danh sách khách hàng.
25. API Gateway gửi gọi đến lớp CustomerController yêu cầu.
26. Lớp CustomerController yêu cầu cho lớp CustomerService.
27. Lớp CustomerService gọi hàm findAll().
28. Hàm findAll() gọi lớp CustomerRepository.
29. Lớp CustomerRepository yêu cầu từ lớp Customer.
30. Lớp Customer tiến hành đóng gói.
31. Lớp Customer trả lại các khách hàng cho hàm CustomerRepository.
32. Lớp CustomerRepository cấp luồng về cho CustomerService.
33. Lớp CustomerService trả lại danh sách hạng khách về CustomerController.
34. Lớp CustomerController phản hồi mảng danh tính cho hàm yêu cầu trên API Gateway.
35. API Gateway trả kết quả về cho hàm render của giao diện CarRentalHistory.jsx.
36. Giao diện CarRentalHistory.jsx đối chiếu mã "customerId" tồn tại trong lịch sử thuê trước đó lên tên người mượn thực tế từ danh sách.
37. Giao diện CarRentalHistory.jsx hiển thị kết quả cho nhân viên bảng các lần thuê (Mã hợp đồng, Tên khách hàng, Ngày nhận xe, Ngày trả xe, Đơn giá thuê, Tiền phạt, Tổng tiền thanh toán). Danh sách được tự động sắp đúng theo thứ tự thời gian mượn.
