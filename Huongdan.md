Nhom3_Zoo/
├── src/main/java/com/example/apartment/
│   ├── config/             # Cấu hình hệ thống (Security, Swagger, CORS)
│   ├── controller/         # Nơi tiếp nhận các Request (REST Controllers)
│   │   ├── AuthController.java
│   │   ├── ResidentController.java
│   │   ├── InvoiceController.java
│   │   └── FeedbackController.java
│   ├── service/            # Interface và Implementation xử lý logic nghiệp vụ
│   │   ├── ResidentService.java
│   │   └── impl/
│   │       └── ResidentServiceImpl.java
│   ├── repository/         # Kết nối Database (Spring Data JPA)
│   │   ├── UserRepository.java
│   │   ├── ResidentRepository.java
│   │   └── InvoiceRepository.java
│   ├── entity/             # Các lớp ánh xạ trực tiếp với bảng Database
│   │   ├── User.java
│   │   ├── Resident.java
│   │   └── Invoice.java
│   ├── dto/                # Data Transfer Object (Hứng dữ liệu từ FE gửi lên)
│   │   ├── request/        # Các class nhận dữ liệu (VD: LoginRequest)
│   │   └── response/       # Các class trả dữ liệu về (VD: UserResponse)
│   ├── exception/          # Xử lý lỗi tập trung (Global Exception Handling)
│   └── utils/              # Các hàm tiện ích (Định dạng ngày, xử lý chuỗi)
├── src/main/resources/
│   ├── application.properties # Cấu hình DB, Port, JWT
│   └── static/             # (Nếu có) Chứa file ảnh, tài liệu tĩnh
└── pom.xml                 # Khai báo thư viện (Maven dependencies)

1. Quy tắc đặt tên nhánh (Branch Naming)
Cấu trúc: loại-nhánh/tên-chức-năng

main: Nhánh chính, chỉ chứa code đã chạy hoàn hảo. Không ai được code trực tiếp trên này.

develop: Nhánh tích hợp. Mọi người xong việc sẽ đẩy code vào đây để ráp bài.

feature/: Dùng cho chức năng mới.

Ví dụ: feature/login, feature/register-resident, feature/invoice-list.

fix/ hoặc bugfix/: Dùng khi sửa lỗi.

Ví dụ: fix/error-cccd-validation.

2. Quy trình làm việc chuẩn cho thành viên
Mỗi khi bắt đầu làm một chức năng (ví dụ: Hóa đơn), thành viên đó phải làm các bước sau:

Cập nhật code mới nhất từ nhóm: git pull origin develop

Tạo nhánh mới để làm: git checkout -b feature/invoice

Code xong thì lưu lại: git add . và git commit -m "feat: thêm giao diện danh sách hóa đơn"

Đẩy lên GitHub: git push origin feature/invoice

Tạo Pull Request (PR): Lên GitHub bấm nút tạo PR để bạn (PM) duyệt code trước khi trộn vào nhánh chính.
Gemini đã nói
Để làm việc nhóm 4 người hiệu quả và không bị "rác" cái GitHub của nhóm, bạn cần đặt ra một bộ quy tắc (Convention) ngay từ đầu. Điều này giúp bạn (PM) kiểm soát được ai đang làm gì và dễ dàng quay lại các phiên bản cũ nếu code bị lỗi.

Dưới đây là bộ quy tắc chuẩn "dân chuyên nghiệp" cho nhóm của bạn:

1. Quy tắc đặt tên nhánh (Branch Naming)
Đừng đặt tên nhánh kiểu code-moi, v1, v2. Hãy dùng cấu trúc: loại-nhánh/tên-chức-năng

main: Nhánh chính, chỉ chứa code đã chạy hoàn hảo. Không ai được code trực tiếp trên này.

develop: Nhánh tích hợp. Mọi người xong việc sẽ đẩy code vào đây để ráp bài.

feature/: Dùng cho chức năng mới.

Ví dụ: feature/login, feature/register-resident, feature/invoice-list.

fix/ hoặc bugfix/: Dùng khi sửa lỗi.

Ví dụ: fix/error-cccd-validation.

2. Quy trình làm việc chuẩn cho thành viên
Mỗi khi bắt đầu làm một chức năng (ví dụ: Hóa đơn), thành viên đó phải làm các bước sau:

Cập nhật code mới nhất từ nhóm: git pull origin develop

Tạo nhánh mới để làm: git checkout -b feature/invoice

Code xong thì lưu lại: git add . và git commit -m "feat: thêm giao diện danh sách hóa đơn"

Đẩy lên GitHub: git push origin feature/invoice

Tạo Pull Request (PR): Lên GitHub bấm nút tạo PR để bạn (PM) duyệt code trước khi trộn vào nhánh chính.

3. Các câu lệnh Git "bỏ túi" cho nhóm
Nhóm lệnh khởi tạo & Cập nhật
Lệnh	Ý nghĩa
git clone <url>	Tải dự án từ GitHub về máy lần đầu tiên.
git pull origin develop	Lấy code mới nhất mà các bạn khác đã đẩy lên về máy mình.
git fetch	Kiểm tra xem trên GitHub có gì mới không (chưa tải về).
Nhóm lệnh làm việc hàng ngày
Lệnh	Ý nghĩa
git checkout -b <tên-nhánh>	Tạo nhánh mới và nhảy sang nhánh đó luôn.
git checkout <tên-nhánh>	Di chuyển qua lại giữa các nhánh (ví dụ về lại main).
git status	Xem mình đã sửa những file nào.
git add .	Xác nhận chuẩn bị lưu tất cả các file đã sửa.
git commit -m "tin nhắn"	Lưu lại trạng thái code kèm ghi chú (Nên ghi tiếng Việt có dấu rõ ràng).
Nhóm lệnh đẩy code & Xử lý lỗi
Lệnh	Ý nghĩa
git push origin <tên-nhánh>	Đẩy nhánh mình vừa làm lên GitHub.
git merge <tên-nhánh>	Gộp code từ nhánh khác vào nhánh hiện tại (Cẩn thận khi dùng).
git checkout -- <file>	Cấp cứu: Xóa bỏ các thay đổi vừa sửa ở 1 file để quay về lúc chưa sửa.
4. Quy tắc viết tin nhắn Commit (Commit Message)
Viết commit rõ ràng giúp bạn làm báo cáo môn Kiểm thử cực nhanh vì nhìn vào lịch sử là biết ngày nào làm xong chức năng nào.

feat: Khi thêm chức năng mới (VD: feat: làm form đăng ký cư dân).

fix: Khi sửa lỗi (VD: fix: sửa lỗi không nhận CCCD 12 số).

docs: Khi viết tài liệu, comment code.

style: Khi chỉ sửa CSS, giao diện (không đổi logic).

