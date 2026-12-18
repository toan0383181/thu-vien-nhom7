package com.nhom7.library.utils;

import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.WriteBatch;
import com.nhom7.library.model.Book;
import com.nhom7.library.model.Category;
import com.nhom7.library.repository.DataCallback;

import java.util.HashMap;
import java.util.Map;

/** Tạo nhanh thể loại và sách mẫu để demo. Chỉ chạy khi chưa có cuốn sách nào. */
public final class SeedData {
    private SeedData() {
    }

    private static final String[] CATEGORIES = {
            "Văn học Việt Nam", "Văn học nước ngoài", "Khoa học", "Công nghệ thông tin", "Kinh tế", "Kỹ năng sống"
    };

    // title, author, publisher, year, category, quantity, description
    private static final Object[][] BOOKS = {
            {"Dế Mèn phiêu lưu ký", "Tô Hoài", "NXB Kim Đồng", 2020, "Văn học Việt Nam", 5,
                    "Cuộc phiêu lưu của chú Dế Mèn qua nhiều vùng đất, học được nhiều bài học về tình bạn và lòng dũng cảm."},
            {"Số đỏ", "Vũ Trọng Phụng", "NXB Văn học", 2018, "Văn học Việt Nam", 3,
                    "Tiểu thuyết trào phúng về xã hội thành thị Việt Nam thời Pháp thuộc."},
            {"Tắt đèn", "Ngô Tất Tố", "NXB Văn học", 2019, "Văn học Việt Nam", 3,
                    "Câu chuyện về chị Dậu và cuộc sống người nông dân trước Cách mạng tháng Tám."},
            {"Nhà giả kim", "Paulo Coelho", "NXB Hội Nhà văn", 2020, "Văn học nước ngoài", 4,
                    "Hành trình theo đuổi ước mơ của chàng chăn cừu Santiago."},
            {"Hoàng tử bé", "Antoine de Saint-Exupéry", "NXB Kim Đồng", 2019, "Văn học nước ngoài", 4,
                    "Câu chuyện về hoàng tử bé đến từ tiểu tinh cầu B612."},
            {"Lược sử thời gian", "Stephen Hawking", "NXB Trẻ", 2021, "Khoa học", 2,
                    "Giới thiệu về vũ trụ, hố đen và thời gian dành cho người đọc phổ thông."},
            {"Sapiens: Lược sử loài người", "Yuval Noah Harari", "NXB Tri thức", 2021, "Khoa học", 3,
                    "Lịch sử loài người từ thời kỳ đồ đá đến hiện đại."},
            {"Clean Code", "Robert C. Martin", "Prentice Hall", 2008, "Công nghệ thông tin", 2,
                    "Các nguyên tắc viết mã nguồn sạch, dễ đọc và dễ bảo trì."},
            {"Head First Java", "Kathy Sierra, Bert Bates", "O'Reilly", 2022, "Công nghệ thông tin", 3,
                    "Học lập trình Java theo phong cách trực quan, dễ hiểu."},
            {"Cha giàu cha nghèo", "Robert Kiyosaki", "NXB Trẻ", 2020, "Kinh tế", 4,
                    "Những bài học về tài chính cá nhân và tư duy làm giàu."},
            {"Đắc nhân tâm", "Dale Carnegie", "NXB Tổng hợp TP.HCM", 2021, "Kỹ năng sống", 5,
                    "Nghệ thuật giao tiếp và thu phục lòng người."},
            {"Tuổi trẻ đáng giá bao nhiêu", "Rosie Nguyễn", "NXB Hội Nhà văn", 2018, "Kỹ năng sống", 3,
                    "Những chia sẻ về học tập, trải nghiệm và phát triển bản thân khi còn trẻ."},
    };

    public static void seed(DataCallback<Integer> callback) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        db.collection(Constants.COLLECTION_BOOKS).limit(1).get()
                .addOnSuccessListener(snapshot -> {
                    if (!snapshot.isEmpty()) {
                        callback.onError("Đã có dữ liệu sách, không tạo thêm");
                        return;
                    }
                    WriteBatch batch = db.batch();
                    Map<String, String> categoryIds = new HashMap<>();
                    for (String name : CATEGORIES) {
                        DocumentReference ref = db.collection(Constants.COLLECTION_CATEGORIES).document();
                        batch.set(ref, new Category(name));
                        categoryIds.put(name, ref.getId());
                    }
                    long now = System.currentTimeMillis();
                    for (int i = 0; i < BOOKS.length; i++) {
                        Object[] row = BOOKS[i];
                        Book book = new Book();
                        book.setTitle((String) row[0]);
                        book.setAuthor((String) row[1]);
                        book.setPublisher((String) row[2]);
                        book.setYear((Integer) row[3]);
                        book.setCategoryName((String) row[4]);
                        book.setCategoryId(categoryIds.get(row[4]));
                        book.setTotalQuantity((Integer) row[5]);
                        book.setAvailableQuantity((Integer) row[5]);
                        book.setDescription((String) row[6]);
                        book.setCoverUrl("");
                        book.setCreatedAt(now - i * 60_000L); // lệch nhau 1 phút để có thứ tự "sách mới"
                        batch.set(db.collection(Constants.COLLECTION_BOOKS).document(), book);
                    }
                    batch.commit()
                            .addOnSuccessListener(v -> callback.onSuccess(BOOKS.length))
                            .addOnFailureListener(e -> callback.onError(ErrorUtils.toMessage(e)));
                })
                .addOnFailureListener(e -> callback.onError(ErrorUtils.toMessage(e)));
    }
}
