1. Phân tích lớp InsecureTokenService
Lớp này có nhiệm vụ:
Tạo Access Token bằng JWT.
Xác thực JWT.
Sử dụng thuật toán ký HS256.

Quá trình tạo token:
return Jwts.builder()
         .setSubject(username)
         .setIssuedAt(Date.from(now))
         .setExpiration(Date.from(expiry))
         .signWith(getSigningKey(), SignatureAlgorithm.HS256)
         .compact();

Khi validate:
Jwts.parserBuilder().setSigningKey(getSigningKey()).build().parseClaimsJws(token);
Nếu chữ ký hợp lệ và token chưa hết hạn thì token được chấp nhận.


2. Lỗ hổng thứ nhất: HARDCODED_SECRET_KEY
- Mã nguồn hiện tại:
private static final String HARDCODED_SECRET_KEY = "ThisIsAVerySecretKeyButItsHardcodedAndTooShort";
Vấn đề : Secret Key được viết trực tiếp trong source code.

- Kịch bản tấn công:
Giả sử hacker Truy cập được source code
Sau đó lấy được ThisIsAVerySecretKeyButItsHardcodedAndTooShort
Hacker hoàn toàn có thể tự tạo JWT fake với secret key lấy được
Do token được ký bằng đúng secret key nên validateToken sẽ trả về true

- Hậu quả
Mạo danh ADMIN
Mạo danh người dùng khác
Truy cập dữ liệu nhạy cảm
Thực hiện giao dịch trái phép
Chiếm toàn bộ hệ thống


3. Lỗ hổng thứ hai: ACCESS_TOKEN_EXPIRATION_DAYS = 30
- Mã nguồn hiện tại
   private static final long ACCESS_TOKEN_EXPIRATION_DAYS = 30;
   Instant expiry = now.plus(ACCESS_TOKEN_EXPIRATION_DAYS, ChronoUnit.DAYS);
Vấn đề : Token tồn tại 30 ngày

- Nếu hacker đánh cắp được token thì hacker có thể sử dụng token đó trong 30 ngày liên tục mà không cần biết mật khẩu.

- Hậu quả: Trong suốt 30 ngày Hacker có thể Đọc dữ liệu, Thực hiện giao dịch, Mạo danh người dùng