# Báo Cáo Tối Ưu Prompt Dynamic Của Prompt Registry

## Phần 1: Tiêu đề bài tập và tóm tắt yêu cầu

### 1. Tiêu đề
Tối ưu hóa Prompt Dynamic của Langfuse Prompt Registry để xử lý yêu cầu giao dịch tài chính an toàn, bảo mật và chính xác cao.

### 2. Tóm tắt yêu cầu
- **Phân tích điểm yếu**: Chỉ ra tại sao prompt cũ (`Hãy giúp tôi thực hiện chuyển khoản từ câu lệnh: {{user_input}}. Trả về JSON chứa: to, amount, bank.`) thiếu an toàn, không ổn định và dễ bị lỗi cấu trúc hoặc tấn công bảo mật.
- **Thiết kế Prompt mới**: Tạo một Prompt sản xuất (Production-ready) hỗ trợ các tham số động như `sender_name`, `current_balance`, `user_input`. Ràng buộc chặt chẽ định dạng JSON đầu ra (Structured Output), có cơ chế Few-Shot learning, kiểm tra số dư và phòng chống các dạng tấn công Prompt Injection/Fraud.
- **Triển khai mã nguồn Java**: Sử dụng Langfuse SDK kết hợp với Spring AI để tải prompt động từ Registry, thực hiện binding tham số động và gửi yêu cầu đến LLM một cách an toàn.

---

## Phần 2: Giả lập cuộc trò chuyện thực tế với AI

### 1. Câu lệnh (Prompt) gửi AI
> "Tôi đang gặp vấn đề với Prompt Registry trong dịch vụ chuyển khoản ngân hàng. Prompt hiện tại là: `Hãy giúp tôi thực hiện chuyển khoản từ câu lệnh: {{user_input}}. Trả về JSON chứa: to, amount, bank.`
> Chatbot thường xuyên trả về JSON bị lỗi markdown, hoặc bị lừa chuyển tiền quá số dư của khách hàng, tệ hơn là dính lỗi Prompt Injection khi người dùng nhập câu lệnh kiểu phá hoại. Hãy giúp tôi:
> 1. Phân tích cụ thể các điểm yếu chí mạng của prompt cũ này trong ngữ cảnh tài chính.
> 2. Viết lại một Prompt tối ưu hóa hoàn chỉnh nhất để đẩy lên Langfuse Registry. Prompt mới phải phân tích được ngữ cảnh số dư (`current_balance`), tên người gửi (`sender_name`), có cấu trúc JSON rõ ràng, vài ví dụ Few-Shot chuẩn và cơ chế phát hiện gian lận (Fraud/System Injection).
> 3. Hướng dẫn tôi viết mã nguồn Java Spring Boot tích hợp Langfuse Java SDK để kéo prompt này về, truyền các tham số động đó và gọi OpenAI thông qua Spring AI."

### 2. Tóm tắt phản hồi của AI
- **Phân tích điểm yếu chí mạng**:
  - *Thiếu Vai Trò (System Role)*: LLM không biết mình là một hệ thống ngân hàng cần tính bảo mật tuyệt đối, dễ bị dẫn dắt bởi input của người dùng.
  - *Thiếu Ràng Buộc Định Dạng*: Không kiểm soát cấu trúc JSON khiến LLM hay kèm theo các cặp thẻ ```json ... ``` hoặc lời giải thích gây lỗi phân tích cú pháp (Parser Exception).
  - *Thiếu Ràng Buộc Nghiệp Vụ (Business Validation)*: Không kiểm tra số dư (`current_balance`), dẫn đến việc chấp nhận giao dịch vượt mức cho phép.
  - *Lỗ Hổng Bảo Mật*: Hoàn toàn không có khả năng chống Prompt Injection hoặc phát hiện hành vi cố tình thay đổi luồng nghiệp vụ của hệ thống.
  - *Thiếu Few-Shot Learning*: LLM không có ví dụ mẫu để tham khảo hành vi đúng trong các tình huống bình thường và bất thường.
- **Đề xuất Prompt Tối ưu**:
  - Cấu trúc hệ thống chặt chẽ với vai trò rõ ràng, phân biệt rạch ròi các tham số động.
  - Quy tắc xử lý cụ thể cho từng trường hợp: Thành công, Thiếu số dư, Dữ liệu rác, Hoạt động đáng ngờ.
  - Yêu cầu nghiêm ngặt trả về JSON thô không chứa markdown.
- **Cung cấp mã nguồn tích hợp**:
  - Cấu trúc file cấu hình Maven `pom.xml` bổ sung các thư viện cần thiết.
  - Các class Java cấu hình Langfuse client, Service thực hiện binding biến động và Controller tiếp nhận request từ người dùng.