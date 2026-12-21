# Chat hỗ trợ khách hàng (Spring Boot + WebSocket)

## 1. Cơ chế WebSocket
- HTTP: client gửi yêu cầu thì server mới trả lời. Muốn có tin mới phải hỏi lại liên tục (polling).
- WebSocket (RFC 6455): một kết nối TCP duy trì lâu dài, hai chiều (full-duplex).
- Bắt tay: client gửi HTTP GET kèm `Upgrade: websocket`, `Sec-WebSocket-Key`; server trả `101 Switching Protocols`, `Sec-WebSocket-Accept`. Sau đó hai bên trao đổi các frame (text, binary, ping, pong, close).
- STOMP: giao thức nhắn tin chạy trên WebSocket, có CONNECT, SUBSCRIBE, SEND, MESSAGE.
- SockJS: phương án dự phòng khi trình duyệt hoặc mạng không dùng được WebSocket.

## 2. Luồng xử lý
Khách gửi `/app/chat/{roomId}` -> `ChatController` -> `ChatService` lưu -> broker phát `/topic/room/{roomId}` (khách và nhân viên nhận) và `/topic/rooms` (nhân viên cập nhật danh sách).

## 3. Chạy bằng Eclipse (cần JDK 17 trở lên và Internet)
1. Giải nén. File > Import > Maven > Existing Maven Projects > chọn thư mục `chat-support` > Finish.
2. Chờ tải thư viện. Nếu lỗi: chuột phải project > Maven > Update Project (Alt+F5).
3. Chuột phải `ChatApplication.java` > Run As > Java Application.
4. Thấy dòng `Started ChatApplication` là chạy thành công.

## 4. Chạy test
Chuột phải project > Run As > JUnit Test. Kết quả mong đợi: 3 test màu xanh.

## 5. Test web
1. Mở http://localhost:8080 (khách) và http://localhost:8080/agent.html (nhân viên).
2. Khách gửi "Xin chào": bên nhân viên hiện mã khách, bấm vào để xem và trả lời.
3. Mở thêm tab khách mới (gõ lại địa chỉ, không dùng Duplicate): mỗi khách một phòng riêng.
4. F12 > Network > WS > tải lại trang: xem handshake 101 và các frame (nên chụp màn hình cho báo cáo).

Lỗi "Port 8080 already in use": đổi `server.port=8081` trong `application.properties`.

## 6. Hạn chế
Chưa có đăng nhập (ai cũng vào được trang nhân viên và xem được lịch sử); lịch sử lưu trong RAM.

## 7. Đưa lên GitHub
Tạo repository rỗng `chat-support` trên github.com (Public, không tạo README). Mở terminal tại thư mục project:

    git init
    git add .
    git commit -m "Chat ho tro khach hang voi Spring Boot WebSocket"
    git branch -M main
    git remote add origin https://github.com/TEN_CUA_BAN/chat-support.git
    git push -u origin main

Sau đó nộp link `https://github.com/TEN_CUA_BAN/chat-support` lên UTEXLMS.
