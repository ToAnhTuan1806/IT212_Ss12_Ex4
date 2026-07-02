# Danh sách Test Case: API Đăng ký mở tài khoản eKYC

| Test Case ID | Loại (Type) | Mô tả (Description) | Dữ liệu đầu vào (Input) | Kết quả mong đợi (Expected Output) |
|---|---|---|---|---|
| TC_01 | Positive | Đăng ký tài khoản thành công với đầy đủ thông tin hợp lệ | fullName="Nguyễn Văn A", phone="0912345678", email="a.nguyen@test.com", citizenId="001090123456", dob="2000-01-01" | Trả về HTTP 200, accountId, accountNumber, status="ACTIVE" |
| TC_02 | Negative | Để trống trường fullName | fullName="", phone="0912345678", email="a@test.com", citizenId="001090123456", dob="2000-01-01" | Trả về lỗi Validation "Họ tên không được để trống" (HTTP 400) |
| TC_03 | Negative | Số điện thoại sai định dạng (thiếu số) | phone="091234567" | Trả về lỗi Validation "Số điện thoại không hợp lệ" |
| TC_04 | Negative | Số điện thoại có chứa ký tự chữ | phone="091234567A" | Trả về lỗi Validation "Số điện thoại không hợp lệ" |
| TC_05 | Negative | Số CCCD sai định dạng (chỉ 11 số) | citizenId="00109012345" | Trả về lỗi Validation "Số CCCD phải bao gồm đúng 12 chữ số" |
| TC_06 | Negative | Số CCCD có chứa ký tự đặc biệt/chữ cái | citizenId="001090ABC456" | Trả về lỗi Validation "Số CCCD phải bao gồm đúng 12 chữ số" |
| TC_07 | Negative | Email sai định dạng (thiếu @) | email="a.nguyentest.com" | Trả về lỗi Validation "Định dạng email không hợp lệ" |
| TC_08 | Negative | Khách hàng dưới 18 tuổi | dob="2012-01-01" (Ví dụ) | Trả về lỗi RuntimeException "Khách hàng chưa đủ 18 tuổi. Không thể mở tài khoản." |
| TC_09 | Negative | Để trống trường ngày sinh (dob) | dob=null | Trả về lỗi Validation "Ngày sinh không được để trống" |
| TC_10 | Negative | Số điện thoại đã tồn tại trên Database | phone="0987654321" (Mock existsByPhone = true) | Trả về lỗi RuntimeException "Số điện thoại đã được sử dụng." |
| TC_11 | Negative | Số CCCD đã tồn tại trên Database | citizenId="030090111222" (Mock existsByCitizenId = true) | Trả về lỗi RuntimeException "Số CCCD đã tồn tại trong hệ thống." |
| TC_12 | Boundary | Khách hàng vừa tròn 18 tuổi (tính đến ngày hiện tại) | dob="[Ngày hiện tại trừ đúng 18 năm]" | Đăng ký thành công, trả về HTTP 200, status="ACTIVE" |
| TC_13 | Boundary | Độ dài tên khách hàng đạt tối đa giới hạn DB (100 ký tự) | fullName="[Chuỗi 100 ký tự]" | Đăng ký thành công, trả về HTTP 200 |
| TC_14 | Boundary | Tên khách hàng ngắn nhất (1 ký tự) | fullName="A" | Đăng ký thành công, trả về HTTP 200 |
