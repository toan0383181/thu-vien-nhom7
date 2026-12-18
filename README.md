# App Thư viện – Nhóm 7

Ứng dụng Android quản lý, giới thiệu và mượn trả sách cho thư viện.
Java + Firebase (Authentication, Cloud Firestore), Android Studio.

## 1. Chạy project lần đầu

**Thành viên nhóm 7:** repo đã có sẵn `app/google-services.json` nối tới Firebase chung của nhóm
(project `thuviennhom7`). Chỉ cần clone về, mở bằng Android Studio và bấm **Run ▶**, bỏ qua bước 2 bên dưới.
Vì có file này nên repo phải để **Private**, chỉ mời thành viên nhóm.

1. Android Studio → **File → New → Project from Version Control** → dán link repo GitHub → **Clone**.
   (Hoặc mở thư mục đã có: **File → Open** → chọn thư mục `LibraryApp`.) Chờ Gradle Sync xong.
2. **Tạo Firebase riêng** (chỉ khi dùng project Firebase khác, ví dụ nhóm khác dùng lại code):
   1. Vào https://console.firebase.google.com → **Create project**.
   2. Bấm biểu tượng Android để thêm app, **Package name** nhập đúng `com.nhom7.library`.
   3. Tải file **google-services.json** và chép vào thư mục `LibraryApp/app/`.
   4. Menu **Build → Authentication → Get started → Email/Password → Enable**.
   5. Menu **Build → Firestore Database → Create database** (chọn vùng `asia-southeast1`).
      Sang tab **Rules**, dán nội dung file `firestore.rules` rồi **Publish**.
3. Bấm **Run ▶**. Chưa có `google-services.json` thì app vẫn chạy được nhưng chỉ hiện thông báo nhắc cấu hình.

## 2. Tạo tài khoản thủ thư

App chỉ cho đăng ký tài khoản **độc giả**. Muốn có thủ thư:
1. Đăng ký một tài khoản bình thường trong app.
2. Vào Firebase Console → Firestore → collection `users` → mở tài khoản đó → sửa `role` từ `reader` thành `librarian`.
3. Đăng xuất rồi đăng nhập lại: app sẽ vào giao diện thủ thư.
4. Ở tab **Thống kê**, bấm **Tạo dữ liệu mẫu** để có sẵn 6 thể loại và 12 cuốn sách.

## 3. Cấu trúc code

```
app/src/main/java/com/nhom7/library/
├── model/        User, Book, Borrow, Category       (dữ liệu)
├── repository/   UserRepository, BookRepository,     (đọc/ghi Firebase)
│                 BorrowRepository, CategoryRepository
├── adapter/      BookAdapter, BorrowAdapter, UserAdapter (RecyclerView)
├── ui/auth/      Splash, Login, Register, HomeRouter (phân quyền)
├── ui/reader/    ReaderMainActivity, Home, Search, MyBooks, Profile, BookDetail
├── ui/admin/     AdminMainActivity, Dashboard, ManageBooks, BorrowManage, Readers, AddEditBook
└── utils/        Constants (quy định mượn trả), DateUtils, FineCalculator, Session, SeedData...
```

Quy định thư viện (đổi trong `utils/Constants.java`): mượn **14 ngày**, phạt **5.000đ/ngày** trễ,
tối đa **5 cuốn** cùng lúc, đang có sách quá hạn thì không được mượn thêm.

### Dữ liệu trên Firestore

| Collection | Trường chính |
|---|---|
| `users/{uid}` | name, email, phone, role (`reader`/`librarian`), status (`active`/`locked`) |
| `categories` | name |
| `books` | title, author, publisher, year, categoryId, categoryName, coverUrl, totalQuantity, availableQuantity, borrowCount |
| `borrows` | userId, userName, bookId, bookTitle, requestDate, borrowDate, dueDate, returnDate, status, fine |

Luồng mượn trả: độc giả bấm **Mượn** → phiếu `pending` → thủ thư **Duyệt** (trừ 1 cuốn, hạn trả +14 ngày)
→ `borrowing` → thủ thư **Xác nhận trả** (tính phạt, cộng lại 1 cuốn) → `returned`.
Quá hạn không lưu riêng mà được tính: đang mượn và đã qua `dueDate`.

## 4. Phân công và việc còn lại

Các chỗ cần làm thêm đều có ghi chú `// TODO (Người X)` trong code. Tìm bằng **View → Tool Windows → TODO**.

| Người | Phụ trách | Việc cần làm thêm |
|---|---|---|
| 1 – Nhóm trưởng | Firebase, GitHub, đăng nhập/phân quyền, ghép code, báo cáo | Quên mật khẩu, kiểm thử toàn app, vẽ Use Case/ERD |
| 2 | Quản lý sách, thể loại (`ManageBooksFragment`, `AddEditBookActivity`) | Tìm sách, CRUD thể loại, chặn xóa sách đang được mượn, xem trước ảnh bìa |
| 3 | Trang chủ, tìm kiếm, chi tiết sách (`HomeFragment`, `SearchFragment`, `BookDetailActivity`) | Banner, sắp xếp kết quả, đánh giá/bình luận sách |
| 4 | Mượn trả (`BorrowRepository`, `BorrowManageFragment`) | Gia hạn, báo mất sách, đặt trước sách đang hết, tìm phiếu |
| 5 | Sách của tôi, hồ sơ, độc giả, thống kê (`MyBooksFragment`, `ProfileFragment`, `ReadersFragment`, `DashboardFragment`) | Sửa hồ sơ, đổi mật khẩu, lịch sử mượn của từng độc giả, biểu đồ |

## 5. Làm việc nhóm với Git

```bash
git checkout -b nguoi2-quan-ly-sach   # mỗi người 1 nhánh
# ... code ...
git add . && git commit -m "Thêm tìm kiếm sách"
git push -u origin nguoi2-quan-ly-sach  # rồi tạo Pull Request vào main
```

Ai sửa file dùng chung (`model/`, `repository/`, `Constants.java`, `strings.xml`) thì báo nhóm trước để tránh xung đột.
