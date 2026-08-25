# Bài 2 — Dò lỗi và refactor tracing

## Lỗi của mã cũ

1. Public/secret key bị hardcode: bị lộ qua Git, artifact, log hoặc ảnh chụp; secret key cho phép ghi telemetry trái phép. Phải revoke key đã lộ, tạo key mới và lấy giá trị từ secret manager/biến môi trường.
2. `user`, số tài khoản nhận và số tiền được ghép plain-text vào input/output. Đây là PII/dữ liệu tài chính; truy cập dashboard hoặc export log có thể làm lộ dữ liệu. Không dùng “mã hóa tự chế” ở client; chỉ gửi bản mask/token nội bộ và mã hóa hạ tầng bằng TLS/KMS.
3. Không có `sessionId`/`userId` nhất quán nên không thể ghép các lượt hội thoại/giao dịch. Dùng ID nội bộ đã pseudonym hóa, không dùng email/CCCD; đặt attributes trên span cha để các span Spring AI là con của nó.
4. `double` không phù hợp tiền tệ (sai số); dùng `BigDecimal`. Code cũng không có trạng thái lỗi, không đóng lifecycle trace một cách an toàn và `System.out.println` không phù hợp audit.

## Nội dung bàn giao

- `LangfuseProperties.java`: bind cấu hình an toàn bằng `@ConfigurationProperties`.
- `LangfuseConfig.java`: kích hoạt properties và tạo `Tracer` dùng bởi Spring AI/OTel.
- `PiiMasker.java`: chỉ tạo representation telemetry đã mask.
- `TransferService.java`: một span cha chứa `langfuse.user.id`, `langfuse.session.id`; các spans Spring AI tự nối vào cùng trace.
- `application.yml`: không chứa khóa thật. Giá trị deploy lấy từ environment/secret manager.

> Với Spring AI, đường tích hợp tracing được Langfuse khuyến nghị là OpenTelemetry OTLP, không phải API `io.langfuse.client` cũ trong đề. Đặt OTLP headers ở secret manager/environment vì Basic Auth chứa secret key. Đừng bật `log-prompt`/`log-completion` cho dữ liệu ngân hàng nếu chưa có filter redaction ở exporter.

## Phụ thuộc Maven cần có

`spring-boot-starter-actuator`, `micrometer-tracing-bridge-otel`, `opentelemetry-spring-boot-starter`, `opentelemetry-exporter-otlp`, và Spring AI starter/model đang dùng.

Tham khảo: [Langfuse + Spring AI](https://langfuse.com/integrations/frameworks/spring-ai), [OTLP migration](https://langfuse.com/integrations/native/opentelemetry/migration-to-v4).
