-- =====================================================================
-- VIETNAM BUS BOOKING PLATFORM - SQL SERVER SCHEMA & SAMPLE DATA
-- Encoding: UTF-8 (N'...' for Vietnamese text)
-- Timezone convention: Asia/Ho_Chi_Minh (server / application level)
-- =====================================================================

USE master;
GO

IF DB_ID(N'VietnamBusBooking') IS NULL
BEGIN
    CREATE DATABASE VietnamBusBooking;
END
GO

USE VietnamBusBooking;
GO

-- =====================================================================
-- 1. DROP EXISTING TABLES (Reverse FK order for clean re-run)
-- =====================================================================
DROP TABLE IF EXISTS SeatHolds;
DROP TABLE IF EXISTS Payments;
DROP TABLE IF EXISTS BookingDetails;
DROP TABLE IF EXISTS Bookings;
DROP TABLE IF EXISTS Promotions;
DROP TABLE IF EXISTS Trips;
DROP TABLE IF EXISTS BusSeats;
DROP TABLE IF EXISTS Buses;
DROP TABLE IF EXISTS BusOperators;
DROP TABLE IF EXISTS BusRoutes;
DROP TABLE IF EXISTS BusCategories;
DROP TABLE IF EXISTS Accounts;
GO

-- =====================================================================
-- 2. CREATE TABLES & CONSTRAINTS
-- =====================================================================

-- 2.1. Accounts (Roles: Customer = Khách hàng, CONSULTANT = Nhân viên nhà xe, ADMIN = Quản trị)
CREATE TABLE Accounts (
    Id                INT IDENTITY(1,1) PRIMARY KEY,
    Username          NVARCHAR(50)  NOT NULL,
    Password          NVARCHAR(255) NOT NULL,
    FullName          NVARCHAR(100) NOT NULL,
    Email             NVARCHAR(120) NOT NULL,
    Phone             NVARCHAR(15)  NOT NULL,
    Address           NVARCHAR(255) NULL,
    Role              NVARCHAR(20)  NOT NULL,
    Active            BIT           NOT NULL CONSTRAINT DF_Accounts_Active DEFAULT 1,
    ResetToken        NVARCHAR(100) NULL,
    ResetTokenExpiry  DATETIME2     NULL,
    CreatedAt         DATETIME2     NOT NULL CONSTRAINT DF_Accounts_CreatedAt DEFAULT SYSDATETIME(),
    CONSTRAINT UQ_Accounts_Username UNIQUE (Username),
    CONSTRAINT UQ_Accounts_Email UNIQUE (Email),
    CONSTRAINT CK_Accounts_Role CHECK (Role IN ('CUSTOMER', 'CONSULTANT', 'ADMIN'))
);
GO

-- 2.2. BusCategories
CREATE TABLE BusCategories (
    Id          INT IDENTITY(1,1) PRIMARY KEY,
    Name        NVARCHAR(100) NOT NULL,
    Description NVARCHAR(500) NULL,
    Active      BIT           NOT NULL CONSTRAINT DF_BusCategories_Active DEFAULT 1,
    CreatedAt   DATETIME2     NOT NULL CONSTRAINT DF_BusCategories_CreatedAt DEFAULT SYSDATETIME(),
    CONSTRAINT UQ_BusCategories_Name UNIQUE (Name)
);
GO

-- 2.3. BusRoutes
CREATE TABLE BusRoutes (
    Id                INT IDENTITY(1,1) PRIMARY KEY,
    Name              NVARCHAR(150)  NOT NULL,
    DepartureProvince NVARCHAR(100)  NOT NULL,
    ArrivalProvince   NVARCHAR(100)  NOT NULL,
    DepartureStation  NVARCHAR(150)  NOT NULL,
    ArrivalStation    NVARCHAR(150)  NOT NULL,
    Distance          INT            NOT NULL,
    EstimatedDuration INT            NOT NULL, -- Đơn vị: phút
    CategoryId        INT            NOT NULL,
    ImageUrl          NVARCHAR(500)  NULL,
    Active            BIT            NOT NULL CONSTRAINT DF_BusRoutes_Active DEFAULT 1,
    Description       NVARCHAR(1000) NULL,
    CONSTRAINT FK_BusRoutes_Category FOREIGN KEY (CategoryId) REFERENCES BusCategories(Id),
    CONSTRAINT CK_BusRoutes_Distance CHECK (Distance > 0),
    CONSTRAINT CK_BusRoutes_Duration CHECK (EstimatedDuration > 0)
);
GO

-- 2.4. BusOperators (Nhân viên nhà xe / Điều hành chuyến)
CREATE TABLE BusOperators (
    Id        INT IDENTITY(1,1) PRIMARY KEY,
    FullName  NVARCHAR(100) NOT NULL,
    Phone     NVARCHAR(15)  NOT NULL,
    Email     NVARCHAR(120) NOT NULL,
    Position  NVARCHAR(100) NOT NULL,
    Active    BIT           NOT NULL CONSTRAINT DF_BusOperators_Active DEFAULT 1,
    AccountId INT           NULL,
    CONSTRAINT FK_BusOperators_Account FOREIGN KEY (AccountId) REFERENCES Accounts(Id),
    CONSTRAINT UQ_BusOperators_AccountId UNIQUE (AccountId)
);
GO

-- 2.5. Buses
CREATE TABLE Buses (
    Id           INT IDENTITY(1,1) PRIMARY KEY,
    OperatorId   INT           NOT NULL,
    BusName      NVARCHAR(100) NOT NULL,
    LicensePlate NVARCHAR(20)  NOT NULL,
    BusType      NVARCHAR(50)  NOT NULL,
    SeatCapacity INT           NOT NULL,
    Amenities    NVARCHAR(255) NULL,
    Description  NVARCHAR(500) NULL,
    Active       BIT           NOT NULL CONSTRAINT DF_Buses_Active DEFAULT 1,
    CONSTRAINT FK_Buses_Operator FOREIGN KEY (OperatorId) REFERENCES BusOperators(Id),
    CONSTRAINT UQ_Buses_LicensePlate UNIQUE (LicensePlate),
    CONSTRAINT CK_Buses_BusType CHECK (BusType IN ('LIMOUSINE', 'SLEEPER', 'SEATER')),
    CONSTRAINT CK_Buses_SeatCapacity CHECK (SeatCapacity > 0)
);
GO

-- 2.6. BusSeats
CREATE TABLE BusSeats (
    Id         INT IDENTITY(1,1) PRIMARY KEY,
    BusId      INT          NOT NULL,
    SeatNumber NVARCHAR(10) NOT NULL,
    SeatType   NVARCHAR(30) NOT NULL,
    Active     BIT          NOT NULL CONSTRAINT DF_BusSeats_Active DEFAULT 1,
    CONSTRAINT FK_BusSeats_Bus FOREIGN KEY (BusId) REFERENCES Buses(Id),
    CONSTRAINT UQ_BusSeats_Bus_SeatNumber UNIQUE (BusId, SeatNumber),
    CONSTRAINT CK_BusSeats_SeatType CHECK (SeatType IN ('NORMAL', 'VIP', 'SLEEPER'))
);
GO

-- 2.7. Trips
CREATE TABLE Trips (
    Id             INT IDENTITY(1,1) PRIMARY KEY,
    RouteId        INT            NOT NULL,
    BusId          INT            NOT NULL,
    OperatorId     INT            NOT NULL,
    DepartureTime  DATETIME2      NOT NULL,
    ArrivalTime    DATETIME2      NOT NULL,
    Price          DECIMAL(18,2)  NOT NULL,
    AvailableSeats INT            NOT NULL,
    Status         NVARCHAR(20)   NOT NULL,
    CreatedAt      DATETIME2      NOT NULL CONSTRAINT DF_Trips_CreatedAt DEFAULT SYSDATETIME(),
    Version        INT            NOT NULL CONSTRAINT DF_Trips_Version DEFAULT 0,
    CONSTRAINT FK_Trips_Route FOREIGN KEY (RouteId) REFERENCES BusRoutes(Id),
    CONSTRAINT FK_Trips_Bus FOREIGN KEY (BusId) REFERENCES Buses(Id),
    CONSTRAINT FK_Trips_Operator FOREIGN KEY (OperatorId) REFERENCES BusOperators(Id),
    CONSTRAINT CK_Trips_Price CHECK (Price > 0),
    CONSTRAINT CK_Trips_AvailableSeats CHECK (AvailableSeats >= 0),
    CONSTRAINT CK_Trips_Time CHECK (ArrivalTime > DepartureTime),
    CONSTRAINT CK_Trips_Status CHECK (Status IN ('OPEN', 'FULL', 'DEPARTED', 'COMPLETED', 'CANCELLED'))
);
GO

-- 2.8. Promotions
CREATE TABLE Promotions (
    Id            INT IDENTITY(1,1) PRIMARY KEY,
    Code          NVARCHAR(30)  NOT NULL,
    Name          NVARCHAR(150) NOT NULL,
    DiscountType  NVARCHAR(20)  NOT NULL,
    DiscountValue DECIMAL(18,2) NOT NULL,
    StartDate     DATETIME2     NOT NULL,
    EndDate       DATETIME2     NOT NULL,
    Active        BIT           NOT NULL CONSTRAINT DF_Promotions_Active DEFAULT 1,
    CONSTRAINT UQ_Promotions_Code UNIQUE (Code),
    CONSTRAINT CK_Promotions_Type CHECK (DiscountType IN ('PERCENT', 'FIXED')),
    CONSTRAINT CK_Promotions_Value CHECK (DiscountValue > 0),
    CONSTRAINT CK_Promotions_Dates CHECK (EndDate >= StartDate)
);
GO

-- 2.9. Bookings
CREATE TABLE Bookings (
    Id             INT IDENTITY(1,1) PRIMARY KEY,
    AccountId      INT           NOT NULL,
    PromotionId    INT           NULL,
    BookingCode    NVARCHAR(30)  NOT NULL,
    BookingDate    DATETIME2     NOT NULL CONSTRAINT DF_Bookings_BookingDate DEFAULT SYSDATETIME(),
    TotalAmount    DECIMAL(18,2) NOT NULL,
    DiscountAmount DECIMAL(18,2) NOT NULL CONSTRAINT DF_Bookings_DiscountAmount DEFAULT 0,
    PaymentStatus  NVARCHAR(20)  NOT NULL,
    BookingStatus  NVARCHAR(20)  NOT NULL,
    ExpiresAt      DATETIME2     NULL,
    Note           NVARCHAR(255) NULL,
    CONSTRAINT FK_Bookings_Account FOREIGN KEY (AccountId) REFERENCES Accounts(Id),
    CONSTRAINT FK_Bookings_Promotion FOREIGN KEY (PromotionId) REFERENCES Promotions(Id),
    CONSTRAINT UQ_Bookings_BookingCode UNIQUE (BookingCode),
    CONSTRAINT CK_Bookings_TotalAmount CHECK (TotalAmount >= 0),
    CONSTRAINT CK_Bookings_DiscountAmount CHECK (DiscountAmount >= 0),
    CONSTRAINT CK_Bookings_PaymentStatus CHECK (PaymentStatus IN ('UNPAID', 'PAID', 'REFUNDED', 'FAILED')),
    CONSTRAINT CK_Bookings_BookingStatus CHECK (BookingStatus IN ('PENDING', 'CONFIRMED', 'PAID', 'CANCELLED', 'EXPIRED'))
);
GO

-- 2.10. BookingDetails
CREATE TABLE BookingDetails (
    Id             INT IDENTITY(1,1) PRIMARY KEY,
    BookingId      INT           NOT NULL,
    TripId         INT           NOT NULL,
    BusSeatId      INT           NOT NULL,
    PassengerName  NVARCHAR(100) NOT NULL,
    PassengerPhone NVARCHAR(15)  NOT NULL,
    UnitPrice      DECIMAL(18,2) NOT NULL,
    Status         NVARCHAR(20)  NOT NULL,
    CONSTRAINT FK_BookingDetails_Booking FOREIGN KEY (BookingId) REFERENCES Bookings(Id),
    CONSTRAINT FK_BookingDetails_Trip FOREIGN KEY (TripId) REFERENCES Trips(Id),
    CONSTRAINT FK_BookingDetails_BusSeat FOREIGN KEY (BusSeatId) REFERENCES BusSeats(Id),
    CONSTRAINT CK_BookingDetails_UnitPrice CHECK (UnitPrice > 0),
    CONSTRAINT CK_BookingDetails_Status CHECK (Status IN ('PENDING', 'CONFIRMED', 'PAID', 'CANCELLED', 'EXPIRED'))
);
GO

-- 2.11. Payments
CREATE TABLE Payments (
    Id              INT IDENTITY(1,1) PRIMARY KEY,
    BookingId       INT           NOT NULL,
    PaymentMethod   NVARCHAR(30)  NOT NULL,
    Amount          DECIMAL(18,2) NOT NULL,
    TransactionCode NVARCHAR(60)  NULL,
    PaymentStatus   NVARCHAR(20)  NOT NULL,
    PaymentDate     DATETIME2     NOT NULL CONSTRAINT DF_Payments_PaymentDate DEFAULT SYSDATETIME(),
    CONSTRAINT FK_Payments_Booking FOREIGN KEY (BookingId) REFERENCES Bookings(Id),
    CONSTRAINT CK_Payments_Method CHECK (PaymentMethod IN ('VNPAY_MOCK', 'MOMO_MOCK', 'BANK_TRANSFER_MOCK', 'CASH')),
    CONSTRAINT CK_Payments_Amount CHECK (Amount >= 0),
    CONSTRAINT CK_Payments_Status CHECK (PaymentStatus IN ('PENDING', 'SUCCESS', 'FAILED', 'REFUNDED'))
);
GO

-- 2.12. SeatHolds (Giữ ghế tạm thời 10 phút trước khi thanh toán)
CREATE TABLE SeatHolds (
    Id        INT IDENTITY(1,1) PRIMARY KEY,
    TripId    INT           NOT NULL,
    BusSeatId INT           NOT NULL,
    SessionId NVARCHAR(100) NOT NULL,
    AccountId INT           NULL,
    ExpiresAt DATETIME2     NOT NULL,
    CreatedAt DATETIME2     NOT NULL CONSTRAINT DF_SeatHolds_CreatedAt DEFAULT SYSDATETIME(),
    CONSTRAINT FK_SeatHolds_Trip FOREIGN KEY (TripId) REFERENCES Trips(Id),
    CONSTRAINT FK_SeatHolds_BusSeat FOREIGN KEY (BusSeatId) REFERENCES BusSeats(Id),
    CONSTRAINT FK_SeatHolds_Account FOREIGN KEY (AccountId) REFERENCES Accounts(Id),
    CONSTRAINT UQ_SeatHolds_Trip_Seat UNIQUE (TripId, BusSeatId)
);
GO

-- =====================================================================
-- 3. INDEXES (Performance + Concurrency Integrity)
-- =====================================================================

-- Filtered Unique Index: Chống đặt trùng ghế ở mức DB cho vé đang hiệu lực,
-- nhưng vẫn cho phép đặt lại ghế đó nếu vé trước đã CANCELLED hoặc EXPIRED.
CREATE UNIQUE INDEX UX_BookingDetails_ActiveSeat
ON BookingDetails(TripId, BusSeatId)
WHERE Status IN ('PENDING', 'CONFIRMED', 'PAID');
GO

CREATE UNIQUE INDEX UX_Payments_TransactionCode
ON Payments(TransactionCode)
WHERE TransactionCode IS NOT NULL;
GO

CREATE INDEX IX_BusRoutes_Provinces ON BusRoutes(DepartureProvince, ArrivalProvince, Active);
CREATE INDEX IX_Trips_Search ON Trips(RouteId, DepartureTime, Status, Price);
CREATE INDEX IX_Bookings_Account ON Bookings(AccountId, BookingDate DESC);
CREATE INDEX IX_BookingDetails_Booking ON BookingDetails(BookingId);
CREATE INDEX IX_SeatHolds_ExpiresAt ON SeatHolds(ExpiresAt);
GO

-- =====================================================================
-- 4. SAMPLE DATA (DEMO ONLY)
-- Mật khẩu demo cho tất cả tài khoản bên dưới là: 123456
-- (Đã hash bằng PBKDF2WithHmacSHA256, 10000 iterations, salted)
-- =====================================================================

-- 4.1. Accounts
INSERT INTO Accounts (Username, Password, FullName, Email, Phone, Address, Role, Active)
VALUES
(N'admin',     N'pbkdf2$10000$Ox9u6ErZVlgqAf6mq3y5zw==$gDH7pWByIGGXlLSod/+c2J/6CknrHoNFkI661l25IB4=', N'Nguyễn Quản Trị',    N'admin@vietnambus.vn',     N'0901000001', N'Quận 1, TP.HCM',             N'ADMIN',      1),
(N'nhanvien1', N'pbkdf2$10000$P5aB7DNj1TeHp2dlJ5MWqw==$b3ri1wzeYBEwxbaCL2MprRkGaAPsOa577Ie1CqdYrzU=', N'Trần Minh Điều Hành', N'nhanvien1@vietnambus.vn', N'0902000002', N'Quận Bình Thạnh, TP.HCM',    N'CONSULTANT', 1),
(N'nhanvien2', N'pbkdf2$10000$jHUy7tH42u/LRUHO7M5weg==$k8hRbGTfp4dFM3QZfJT7vpu4fcFW3wGNU/0XYoZ3Huw=', N'Lê Hoàng Phụ Trách',  N'nhanvien2@vietnambus.vn', N'0903000003', N'Quận Hai Bà Trưng, Hà Nội',  N'CONSULTANT', 1),
(N'khach1',    N'pbkdf2$10000$s/CbJGg+6wzTIDwN7Rd5Fw==$YirPeLVDnvbmvRgaI56/+Z6OA9c8QRkuAhpn3AhlUyY=', N'Phạm Anh Duy',        N'duy.pham@example.com',    N'0335760073', N'TP. Thủ Đức, TP.HCM',        N'CUSTOMER',    1),
(N'khach2',    N'pbkdf2$10000$Nc/WXKlcfZ1W95UMTdLb+A==$wOSaoKKp6kqnU2YmSNKryqFrUbfKo6Ea0TXBsm8/GtE=', N'Võ Thị Minh Thư',     N'thu.vo@example.com',      N'0912345678', N'Quận Ninh Kiều, Cần Thơ',    N'CUSTOMER',    1),
(N'khach3',    N'pbkdf2$10000$cj8uIYmX4t2lrNZTOk105Q==$q3n2o3lDY9xKn2pnfn+PQwbRzcIXe/ZRO1JUv9vlLBk=', N'Đặng Quốc Bảo',       N'bao.dang@example.com',    N'0987654321', N'Quận Hải Châu, Đà Nẵng',     N'CUSTOMER',    1);
GO

-- 4.2. BusCategories
INSERT INTO BusCategories (Name, Description, Active)
VALUES
(N'Tuyến Miền Nam - Tây Nguyên', N'Các tuyến kết nối TP.HCM với Đà Lạt, Vũng Tàu, Phan Thiết và Đồng bằng sông Cửu Long', 1),
(N'Tuyến Miền Trung - Duyên Hải', N'Các tuyến đường dài kết nối TP.HCM với Nha Trang và các tỉnh duyên hải Nam Trung Bộ', 1),
(N'Tuyến Miền Bắc',               N'Các tuyến cao tốc khu vực đồng bằng sông Hồng và vùng phụ cận Hà Nội', 1);
GO

-- 4.3. BusRoutes (6 tuyến phổ biến tại Việt Nam)
INSERT INTO BusRoutes (Name, DepartureProvince, ArrivalProvince, DepartureStation, ArrivalStation, Distance, EstimatedDuration, CategoryId, ImageUrl, Active, Description)
VALUES
(N'TP.HCM - Đà Lạt',    N'TP.HCM', N'Lâm Đồng',          N'Bến xe Miền Đông Mới', N'Bến xe Liên tỉnh Đà Lạt', 305, 420, 1, N'/images/routes/hcm-dalat.jpg',     1, N'Tuyến du lịch cao nguyên phổ biến qua cao tốc Dầu Giây - Liên Khương.'),
(N'TP.HCM - Nha Trang', N'TP.HCM', N'Khánh Hòa',         N'Bến xe Miền Đông Mới', N'Bến xe Phía Nam Nha Trang', 430, 480, 2, N'/images/routes/hcm-nhatrang.jpg',  1, N'Tuyến đường biển đêm êm ái với dòng xe Limousine phòng nằm cao cấp.'),
(N'TP.HCM - Cần Thơ',   N'TP.HCM', N'Cần Thơ',           N'Bến xe Miền Tây',      N'Bến xe Trung tâm Cần Thơ', 170, 210, 1, N'/images/routes/hcm-cantho.jpg',    1, N'Tuyến miền Tây qua cao tốc Trung Lương - Mỹ Thuận, khởi hành liên tục.'),
(N'TP.HCM - Vũng Tàu',  N'TP.HCM', N'Bà Rịa - Vũng Tàu', N'Bến xe Miền Đông',     N'Bến xe Vũng Tàu',          105, 135, 1, N'/images/routes/hcm-vungtau.jpg',   1, N'Xe Limousine ghế ngả cao cấp đi cao tốc Long Thành, trung chuyển tận nơi.'),
(N'TP.HCM - Phan Thiết',N'TP.HCM', N'Bình Thuận',        N'Bến xe Miền Đông Mới', N'Bến xe Bắc Phan Thiết',    185, 180, 1, N'/images/routes/hcm-phanthiet.jpg', 1, N'Di chuyển nhanh qua cao tốc Phan Thiết - Dầu Giây chỉ khoảng 3 giờ.'),
(N'Hà Nội - Hải Phòng', N'Hà Nội', N'Hải Phòng',         N'Bến xe Nước Ngầm',     N'Bến xe Thượng Lý',         120, 110, 3, N'/images/routes/hn-haiphong.jpg',   1, N'Tuyến cao tốc 5B Hà Nội - Hải Phòng, xe Limousine chạy êm và đúng giờ.');
GO

-- 4.4. BusOperators
INSERT INTO BusOperators (FullName, Phone, Email, Position, Active, AccountId)
VALUES
(N'Trần Minh Điều Hành', N'0902000002', N'nhanvien1@vietnambus.vn', N'Điều hành tuyến Miền Nam', 1, 2),
(N'Lê Hoàng Phụ Trách',  N'0903000003', N'nhanvien2@vietnambus.vn', N'Điều hành tuyến Miền Bắc & Trung', 1, 3),
(N'Nguyễn Văn Thành',    N'0904000004', N'thanh.operator@vietnambus.vn', N'Trưởng ca tuyến ngắn', 1, NULL);
GO

-- 4.5. Buses
INSERT INTO Buses (OperatorId, BusName, LicensePlate, BusType, SeatCapacity, Amenities, Description, Active)
VALUES
(1, N'Phương Nam Limousine 22 Phòng', N'51B-22001', N'LIMOUSINE', 22, N'WiFi 5G, Màn hình LCD, Sạc USB-C, Nước suối, Chăn gối', N'Xe Limousine phòng đơn có rèm che riêng tư', 1),
(1, N'Cao Nguyên Giường Nằm 34 Chỗ',  N'51B-34002', N'SLEEPER',   34, N'WiFi, Điều hòa, Nước uống, Khăn lạnh',                  N'Xe giường nằm 2 tầng êm ái', 1),
(2, N'Duyên Hải VIP Limousine 22P',   N'51B-22003', N'LIMOUSINE', 22, N'WiFi, Massage nhẹ, Sạc USB, Đèn đọc sách',             N'Chuyên tuyến đêm TP.HCM - Nha Trang', 1),
(3, N'Biển Xanh Limousine 16 Ghế',    N'51B-16004', N'SEATER',    16, N'WiFi, Ghế ngả da cao cấp, Nước uống',                  N'Phù hợp tuyến ngắn Vũng Tàu - Cần Thơ', 1),
(2, N'Đất Cảng Express 20 Ghế',       N'29B-20005', N'SEATER',    20, N'WiFi, Cổng sạc, Cốp hành lý rộng',                     N'Chuyên tuyến cao tốc Hà Nội - Hải Phòng', 1);
GO

-- 4.6. BusSeats (Sinh ghế tự động chuẩn theo sức chứa từng xe)
-- Bus 1 (22 phòng: A01-A11 tầng dưới, B01-B11 tầng trên)
DECLARE @i INT = 1;
WHILE @i <= 11
BEGIN
    INSERT INTO BusSeats (BusId, SeatNumber, SeatType, Active)
    VALUES
        (1, CONCAT('A', RIGHT('0' + CAST(@i AS VARCHAR(2)), 2)), 'VIP', 1),
        (1, CONCAT('B', RIGHT('0' + CAST(@i AS VARCHAR(2)), 2)), 'VIP', 1);
    SET @i += 1;
END

-- Bus 2 (34 giường: A01-A17 tầng dưới, B01-B17 tầng trên)
SET @i = 1;
WHILE @i <= 17
BEGIN
    INSERT INTO BusSeats (BusId, SeatNumber, SeatType, Active)
    VALUES
        (2, CONCAT('A', RIGHT('0' + CAST(@i AS VARCHAR(2)), 2)), 'SLEEPER', 1),
        (2, CONCAT('B', RIGHT('0' + CAST(@i AS VARCHAR(2)), 2)), 'SLEEPER', 1);
    SET @i += 1;
END

-- Bus 3 (22 phòng VIP)
SET @i = 1;
WHILE @i <= 11
BEGIN
    INSERT INTO BusSeats (BusId, SeatNumber, SeatType, Active)
    VALUES
        (3, CONCAT('A', RIGHT('0' + CAST(@i AS VARCHAR(2)), 2)), 'VIP', 1),
        (3, CONCAT('B', RIGHT('0' + CAST(@i AS VARCHAR(2)), 2)), 'VIP', 1);
    SET @i += 1;
END

-- Bus 4 (16 ghế ngồi: G01-G16)
SET @i = 1;
WHILE @i <= 16
BEGIN
    INSERT INTO BusSeats (BusId, SeatNumber, SeatType, Active)
    VALUES (4, CONCAT('G', RIGHT('0' + CAST(@i AS VARCHAR(2)), 2)), 'NORMAL', 1);
    SET @i += 1;
END

-- Bus 5 (20 ghế ngồi: G01-G20)
SET @i = 1;
WHILE @i <= 20
BEGIN
    INSERT INTO BusSeats (BusId, SeatNumber, SeatType, Active)
    VALUES (5, CONCAT('G', RIGHT('0' + CAST(@i AS VARCHAR(2)), 2)), 'NORMAL', 1);
    SET @i += 1;
END
GO

-- 4.7. Trips (Dùng DATEADD dựa trên ngày hiện tại để luôn có chuyến sắp chạy + 2 chuyến đã hoàn thành cho báo cáo)
DECLARE @Today DATETIME2 = CAST(CAST(GETDATE() AS DATE) AS DATETIME2);

INSERT INTO Trips (RouteId, BusId, OperatorId, DepartureTime, ArrivalTime, Price, AvailableSeats, Status)
VALUES
-- Chuyến đã hoàn thành trong quá khứ (phục vụ báo cáo doanh thu)
(1, 1, 1, DATEADD(HOUR, 22, DATEADD(DAY, -5, @Today)), DATEADD(HOUR, 29, DATEADD(DAY, -5, @Today)), 420000, 19, 'COMPLETED'),
(2, 3, 2, DATEADD(HOUR, 21, DATEADD(DAY, -3, @Today)), DATEADD(HOUR, 29, DATEADD(DAY, -3, @Today)), 520000, 20, 'COMPLETED'),
-- Các chuyến sắp khởi hành (OPEN)
(1, 1, 1, DATEADD(HOUR, 22, DATEADD(DAY, 1, @Today)), DATEADD(HOUR, 29, DATEADD(DAY, 1, @Today)), 420000, 20, 'OPEN'), -- Id=3 (2 ghế đã đặt)
(1, 2, 1, DATEADD(HOUR,  8, DATEADD(DAY, 2, @Today)), DATEADD(HOUR, 15, DATEADD(DAY, 2, @Today)), 290000, 34, 'OPEN'),
(2, 3, 2, DATEADD(HOUR, 21, DATEADD(DAY, 1, @Today)), DATEADD(HOUR, 29, DATEADD(DAY, 1, @Today)), 520000, 21, 'OPEN'), -- Id=5 (1 ghế đang CONFIRMED)
(3, 4, 1, DATEADD(HOUR,  7, DATEADD(DAY, 1, @Today)), DATEADD(MINUTE, 210, DATEADD(HOUR, 7, DATEADD(DAY, 1, @Today))), 180000, 16, 'OPEN'),
(3, 2, 1, DATEADD(HOUR, 14, DATEADD(DAY, 2, @Today)), DATEADD(MINUTE, 210, DATEADD(HOUR, 14, DATEADD(DAY, 2, @Today))), 195000, 34, 'OPEN'),
(4, 4, 3, DATEADD(HOUR,  9, DATEADD(DAY, 1, @Today)), DATEADD(MINUTE, 135, DATEADD(HOUR, 9, DATEADD(DAY, 1, @Today))), 160000, 15, 'OPEN'), -- Id=8 (1 ghế PENDING)
(5, 1, 1, DATEADD(HOUR, 10, DATEADD(DAY, 3, @Today)), DATEADD(HOUR, 13, DATEADD(DAY, 3, @Today)), 240000, 22, 'OPEN'),
(6, 5, 2, DATEADD(HOUR,  8, DATEADD(DAY, 1, @Today)), DATEADD(MINUTE, 110, DATEADD(HOUR, 8, DATEADD(DAY, 1, @Today))), 220000, 20, 'OPEN'),
(6, 5, 2, DATEADD(HOUR, 15, DATEADD(DAY, 2, @Today)), DATEADD(MINUTE, 110, DATEADD(HOUR, 15, DATEADD(DAY, 2, @Today))), 220000, 20, 'OPEN');
GO

-- 4.8. Promotions
INSERT INTO Promotions (Code, Name, DiscountType, DiscountValue, StartDate, EndDate, Active)
VALUES
(N'GIAM10',    N'Giảm 10% vé đặt sớm',           N'PERCENT', 10.00,    DATEADD(DAY, -10, SYSDATETIME()), DATEADD(DAY, 60, SYSDATETIME()), 1),
(N'CHAOHE50K', N'Giảm trực tiếp 50.000đ hóa đơn', N'FIXED',   50000.00, DATEADD(DAY, -5,  SYSDATETIME()), DATEADD(DAY, 45, SYSDATETIME()), 1),
(N'VIP20',     N'Ưu đãi thành viên VIP 20%',      N'PERCENT', 20.00,    DATEADD(DAY, -1,  SYSDATETIME()), DATEADD(DAY, 30, SYSDATETIME()), 1);
GO

-- 4.9. Bookings, BookingDetails & Payments mẫu
-- Booking 1 (PAID - Trip 1 quá khứ, 3 ghế trên Bus 1, áp mã GIAM10)
INSERT INTO Bookings (AccountId, PromotionId, BookingCode, BookingDate, TotalAmount, DiscountAmount, PaymentStatus, BookingStatus, Note)
VALUES
(4, 1, N'VBB20260001', DATEADD(DAY, -6, SYSDATETIME()), 1134000, 126000, N'PAID', N'PAID', N'Đón tại cổng Bến xe Miền Đông Mới');

-- Booking 2 (PAID - Trip 2 quá khứ, 2 ghế trên Bus 3)
INSERT INTO Bookings (AccountId, PromotionId, BookingCode, BookingDate, TotalAmount, DiscountAmount, PaymentStatus, BookingStatus, Note)
VALUES
(5, NULL, N'VBB20260002', DATEADD(DAY, -4, SYSDATETIME()), 1040000, 0, N'PAID', N'PAID', N'Có hành lý xách tay');

-- Booking 3 (PAID - Trip 3 sắp chạy, 2 ghế trên Bus 1)
INSERT INTO Bookings (AccountId, PromotionId, BookingCode, BookingDate, TotalAmount, DiscountAmount, PaymentStatus, BookingStatus, Note)
VALUES
(4, 2, N'VBB20260003', DATEADD(HOUR, -3, SYSDATETIME()), 790000, 50000, N'PAID', N'PAID', N'Chọn tầng dưới gần cửa');

-- Booking 4 (CONFIRMED - Trip 5 sắp chạy, 1 ghế trên Bus 3)
INSERT INTO Bookings (AccountId, PromotionId, BookingCode, BookingDate, TotalAmount, DiscountAmount, PaymentStatus, BookingStatus, Note)
VALUES
(6, NULL, N'VBB20260004', DATEADD(HOUR, -2, SYSDATETIME()), 520000, 0, N'UNPAID', N'CONFIRMED', N'Thanh toán khi lên xe');

-- Booking 5 (PENDING - Trip 8 sắp chạy, 1 ghế giữ tạm trên Bus 4)
INSERT INTO Bookings (AccountId, PromotionId, BookingCode, BookingDate, TotalAmount, DiscountAmount, PaymentStatus, BookingStatus, ExpiresAt, Note)
VALUES
(5, NULL, N'VBB20260005', DATEADD(MINUTE, -2, SYSDATETIME()), 160000, 0, N'UNPAID', N'PENDING', DATEADD(MINUTE, 8, SYSDATETIME()), N'Đang chờ thanh toán');

-- Booking 6 (CANCELLED - lịch sử vé đã hủy trên Trip 3, ghế A05 để test Filtered Unique Index cho phép đặt lại)
INSERT INTO Bookings (AccountId, PromotionId, BookingCode, BookingDate, TotalAmount, DiscountAmount, PaymentStatus, BookingStatus, Note)
VALUES
(6, NULL, N'VBB20260006', DATEADD(DAY, -1, SYSDATETIME()), 420000, 0, N'REFUNDED', N'CANCELLED', N'Khách đổi lịch trình');
GO

-- BookingDetails (tra cứu BusSeatId thực tế theo BusId & SeatNumber)
DECLARE @B1_A01 INT = (SELECT Id FROM BusSeats WHERE BusId = 1 AND SeatNumber = 'A01');
DECLARE @B1_A02 INT = (SELECT Id FROM BusSeats WHERE BusId = 1 AND SeatNumber = 'A02');
DECLARE @B1_A03 INT = (SELECT Id FROM BusSeats WHERE BusId = 1 AND SeatNumber = 'A03');
DECLARE @B1_A05 INT = (SELECT Id FROM BusSeats WHERE BusId = 1 AND SeatNumber = 'A05');
DECLARE @B3_A01 INT = (SELECT Id FROM BusSeats WHERE BusId = 3 AND SeatNumber = 'A01');
DECLARE @B3_B01 INT = (SELECT Id FROM BusSeats WHERE BusId = 3 AND SeatNumber = 'B01');
DECLARE @B4_G01 INT = (SELECT Id FROM BusSeats WHERE BusId = 4 AND SeatNumber = 'G01');

INSERT INTO BookingDetails (BookingId, TripId, BusSeatId, PassengerName, PassengerPhone, UnitPrice, Status)
VALUES
-- Booking 1 (Trip 1)
(1, 1, @B1_A01, N'Phạm Anh Duy',    N'0335760073', 420000, N'PAID'),
(1, 1, @B1_A02, N'Nguyễn Thị Hoa',  N'0335760074', 420000, N'PAID'),
(1, 1, @B1_A03, N'Phạm Gia Huy',    N'0335760075', 420000, N'PAID'),
-- Booking 2 (Trip 2)
(2, 2, @B3_A01, N'Võ Thị Minh Thư', N'0912345678', 520000, N'PAID'),
(2, 2, @B3_B01, N'Võ Văn Tuấn',     N'0912345679', 520000, N'PAID'),
-- Booking 3 (Trip 3)
(3, 3, @B1_A01, N'Phạm Anh Duy',    N'0335760073', 420000, N'PAID'),
(3, 3, @B1_A02, N'Trần Quốc Khánh', N'0909111222', 420000, N'PAID'),
-- Booking 4 (Trip 5)
(4, 5, @B3_A01, N'Đặng Quốc Bảo',   N'0987654321', 520000, N'CONFIRMED'),
-- Booking 5 (Trip 8)
(5, 8, @B4_G01, N'Võ Thị Minh Thư', N'0912345678', 160000, N'PENDING'),
-- Booking 6 (Trip 3 - CANCELLED)
(6, 3, @B1_A05, N'Đặng Quốc Bảo',   N'0987654321', 420000, N'CANCELLED');
GO

-- Payments
INSERT INTO Payments (BookingId, PaymentMethod, Amount, TransactionCode, PaymentStatus, PaymentDate)
VALUES
(1, N'VNPAY_MOCK', 1134000, N'TXN-VNP-20260001', N'SUCCESS',  DATEADD(DAY, -6, SYSDATETIME())),
(2, N'MOMO_MOCK',  1040000, N'TXN-MMO-20260002', N'SUCCESS',  DATEADD(DAY, -4, SYSDATETIME())),
(3, N'VNPAY_MOCK',  790000, N'TXN-VNP-20260003', N'SUCCESS',  DATEADD(HOUR, -3, SYSDATETIME())),
(6, N'VNPAY_MOCK',  420000, N'TXN-VNP-20260006', N'REFUNDED', DATEADD(DAY, -1, SYSDATETIME()));
GO
