# UPL Compiler

Project dùng **JFlex** (lexer) + **Java CUP** (parser LALR(1)), viết bằng Java 17+.

## Yêu cầu

- JDK 17 trở lên.

## Build và chạy (Windows)

```bat
.\build.bat
```
Sinh `gen/upl/Lexer.java` (JFlex), sinh `gen/upl/Parser.java` và `sym.java` (CUP), biên dịch vào `out/` và đóng gói thành `upl.jar` (chạy độc lập: trong jar có sẵn runtime CUP và Jasmin 2.4).

## Dịch từ dòng lệnh (kiểm thử và chấm tự động)

```bat
java -jar upl.jar test01.upl
```

Trình biên dịch dịch đầy đủ rồi tự kết thúc, không cần nhập gì thêm. Các file kết quả nằm cùng thư mục với file nguồn, tên lấy từ tên file nguồn bằng cách thay đuôi:

| File | Nội dung | Khi nào được sinh |
|---|---|---|
| `test01.tac` | Mã ba địa chỉ (TAC) | khi sinh TAC thành công |
| `test01.j` | Mã Jasmin | khi sinh mã Jasmin thành công |
| `test01.class` | Java bytecode, class tên `test01` | khi hợp dịch thành công |
| `test01.log` | Log biên dịch dạng JSON (UTF-8) | mọi lần dịch, kể cả khi có lỗi |

Chạy class đã sinh: `java -cp . test01`. Mã thoát: `0` nếu dịch thành công, `1` nếu có lỗi, `2` nếu gọi sai cách. `.tac`, `.j`, `.class` còn lại từ lần dịch trước bị xóa trước khi dịch, nên thư mục chỉ chứa kết quả của lần dịch gần nhất. Có thể truyền nhiều file hoặc một thư mục. `.\run.bat test01.upl` cũng chạy đúng chế độ này.

File `.log` gồm năm trường `source`, `status` (`success`/`failed`), `errors`, `symbols`, `tac`. Mỗi lỗi có `code`, `line` (null nếu lỗi không gắn với dòng nào), `message`. `symbols` là null khi còn lỗi từ vựng/cú pháp (chưa phân tích ngữ nghĩa); khi chỉ có lỗi ngữ nghĩa, bảng ký hiệu vẫn được giữ. `tac` là null khi chưa sinh được TAC. Mỗi lệnh TAC là mảng `[op, arg1, arg2, result]`.

Mọi thông báo của trình biên dịch (lỗi, kết quả, hướng dẫn sử dụng, cây AST) đều là tiếng Anh, chỉ dùng ký tự ASCII, nên hiển thị đúng trên console ở mọi bảng mã. Ký tự ngoài ASCII chỉ xuất hiện khi thông báo trích lại chính nội dung file nguồn, ví dụ định danh sai `tổng`.

| Mã lỗi | Giai đoạn |
|---|---|
| `LEX` | Phân tích từ vựng |
| `SYN` | Phân tích cú pháp |
| `AST` | Dựng AST |
| `SEM` | Phân tích ngữ nghĩa |
| `TAC` | Sinh mã trung gian |
| `JVM` | Sinh Java bytecode (Jasmin, hợp dịch, giới hạn 64 KB, tên class) |
| `OTH` | Lỗi khác (không tìm thấy file, lỗi đọc/ghi file) |

(`OPT` có trong bảng phân loại nhưng compiler chưa được tối ưu.)

## Các chế độ khác

```bat
.\run.bat --ast examples\semantic_errors\01_vidu_de_bai.upl :: phân tích đầy đủ: in lỗi + AST
.\run.bat --tokens examples\valid\04_vong_lap.upl       :: chỉ chạy lexer: in danh sách token
.\run.bat --symbols examples\valid\08_pham_vi.upl       :: in bảng ký hiệu
.\run.bat --tac examples\valid\08_pham_vi.upl           :: in TAC dạng văn bản
.\run.bat --quads examples\valid\03_if_long_nhau.upl    :: in TAC dạng bảng bộ bốn
.\run.bat --run-tac examples\valid\07_tinh_giai_thua.upl :: chạy TAC bằng bộ thông dịch, in kết quả
.\run.bat --jasmin examples\valid\03_if_long_nhau.upl   :: in mã Jasmin
.\run.bat --compile examples\valid\07_tinh_giai_thua.upl :: ghi .tac, .j, .class (class Upl_...) vào build\ (đổi bằng -d thư_mục)
.\run.bat --exec examples\valid\07_tinh_giai_thua.upl   :: dịch rồi chạy file .class trên JVM
java -cp build Upl_07_tinh_giai_thua                  :: chạy lại file .class đã sinh
.\run.bat --test examples                               :: chạy toàn bộ ví dụ, so với kết quả mong đợi
```

## Kiểm thử

**Bộ chương trình test** trong `examples/` gồm 38 file: 4 file lỗi từ vựng, 10 file lỗi cú pháp, 7 file lỗi ngữ nghĩa, 16 chương trình đúng và 1 chương trình lớn (`large/`, có nhánh dài hơn 32 KB). Chương trình đúng gồm thuật toán (giai thừa, Fibonacci, số nguyên tố, căn bậc hai nguyên), phạm vi và biến che nhau, mọi dạng điều kiện, giá trị mặc định, hằng số ở ranh giới các lệnh JVM, hơn 255 biến, vòng lặp 100.000 lần và tràn số.

`run.bat --test examples` chạy mọi file `.upl` và so với các dòng chú thích trong file:

- `// expect-errors: N`: số lỗi mong đợi (không có dòng này nghĩa là 0 lỗi).
- `// expect-lines: 9 16 19`: dòng của từng lỗi.
- `// expect-output: 45 0 1 true`: các giá trị được in. Chương trình đúng được chạy hai lần: thông dịch TAC, và dịch thành `.class` rồi chạy trên một JVM riêng. Cả hai output phải khớp.

Thêm `--report` để ghi bảng kết quả mong đợi và thực tế của từng file, kèm toàn bộ thông báo lỗi, ra file Markdown:

```bat
run.bat --test examples --report docs\KetQuaKiemThu.md
```

**FuzzTest**:
1. Sinh ngẫu nhiên các chương trình UPL hợp lệ (vòng lặp lồng nhau, biến che nhau, tràn số…).
2. Tính output mong đợi bằng một bộ thông dịch AST viết độc lập với các bước sinh mã.
3. So output đó với output khi thông dịch TAC và khi chạy bytecode trên JVM (có bật verifier).

Các chế độ khác:
- `--mutate` làm hỏng chương trình ngẫu nhiên để kiểm tra trình biên dịch chỉ báo lỗi chứ không bị crash.
- `--far` buộc mọi lệnh nhảy dùng dạng nhảy xa, để kiểm tra phép biến đổi dành cho chương trình lớn trên nhiều chương trình nhỏ.

```bat
fuzz.bat 20000 1           :: 20000 chương trình, seed bắt đầu từ 1
fuzz.bat 5000 1 --mutate   :: chương trình bị làm hỏng
fuzz.bat 5000 1 --far      :: mọi lệnh nhảy dùng goto_w
```
