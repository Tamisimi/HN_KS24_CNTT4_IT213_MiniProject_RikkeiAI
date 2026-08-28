# Rikkei Internal AI Assistant

RESTful AI Assistant: **RAG (PGVector)** + **Tool Calling** + **JPA Business Data**

## Stack
- Java 21, Spring Boot 3.4, Spring AI
- PostgreSQL + PGVector (Supabase)
- OpenRouter / OpenAI embeddings

## Cấu hình env

```bash
export DATABASE_URL=jdbc:postgresql://db.xxx.supabase.co:5432/postgres
export DATABASE_USERNAME=postgres
export DATABASE_PASSWORD=your-password
export OPEN_ROUTER_API_KEY=sk-or-v1-...
export OPEN_ROUTER_BASED_URL=https://openrouter.ai/api/v1
export OPEN_ROUTER_MODEL=google/gemini-2.5-flash
```

## Chạy

```bash
./gradlew bootRun
```

Lần đầu: seed department/employee/leave + auto ingest `Rikkeisoft_SoTayNhanVien_2026.pdf` nếu vector_store trống.

Đặt file PDF vào `src/main/resources/Rikkeisoft_SoTayNhanVien_2026.pdf` trước khi chạy ingest.

## API

| Method | Endpoint | Mô tả |
|--------|----------|--------|
| POST | `/api/documents/ingest` | Vector hóa PDF classpath |
| POST | `/api/documents/upload` | Upload + ingest |
| GET | `/api/documents` | Danh sách |
| GET | `/api/documents/search?keyword=` | Tìm |
| DELETE | `/api/documents/{id}` | Xóa meta |
| POST | `/api/chat` | body `{"message":"..."}` |
| GET | `/api/employees` | NV |
| GET | `/api/departments` | Phòng ban |
| GET | `/api/leave-requests` | Nghỉ phép |

## Tools (5)
1. searchEmployee
2. searchDepartment
3. countEmployeesByDepartment
4. findLeaveRequests
5. findEmployeesByDepartment
