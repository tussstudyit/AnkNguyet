CREATE DATABASE IF NOT EXISTS bookstore_manager
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE bookstore_manager;

CREATE TABLE IF NOT EXISTS users (
    id BIGINT NOT NULL AUTO_INCREMENT,
    email VARCHAR(190) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    full_name VARCHAR(120) NOT NULL,
    phone VARCHAR(20) NULL,
    role VARCHAR(20) NOT NULL,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_users_email (email),
    KEY idx_users_phone (phone)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS books (
    id BIGINT NOT NULL AUTO_INCREMENT,
    isbn VARCHAR(20) NOT NULL,
    title VARCHAR(255) NOT NULL,
    author VARCHAR(160) NOT NULL,
    category VARCHAR(100) NOT NULL,
    publisher VARCHAR(160) NULL,
    description TEXT NULL,
    image_url VARCHAR(500) NULL,
    price DECIMAL(15,2) NOT NULL,
    stock_on_hand INT NOT NULL DEFAULT 0,
    stock_reserved INT NOT NULL DEFAULT 0,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    version BIGINT NOT NULL DEFAULT 0,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_books_isbn (isbn),
    KEY idx_books_title (title),
    KEY idx_books_category (category),
    CONSTRAINT chk_books_price CHECK (price >= 0),
    CONSTRAINT chk_books_stock_on_hand CHECK (stock_on_hand >= 0),
    CONSTRAINT chk_books_stock_reserved CHECK (stock_reserved >= 0)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS cart_items (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    book_id BIGINT NOT NULL,
    quantity INT NOT NULL,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_cart_user_book (user_id, book_id),
    CONSTRAINT fk_cart_user FOREIGN KEY (user_id) REFERENCES users(id),
    CONSTRAINT fk_cart_book FOREIGN KEY (book_id) REFERENCES books(id),
    CONSTRAINT chk_cart_quantity CHECK (quantity > 0)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS orders (
    id BIGINT NOT NULL AUTO_INCREMENT,
    order_code VARCHAR(32) NOT NULL,
    user_id BIGINT NULL,
    order_source VARCHAR(20) NOT NULL,
    status VARCHAR(30) NOT NULL,
    payment_status VARCHAR(30) NOT NULL,
    reserved_until DATETIME(6) NULL,
    qr_token VARCHAR(100) NULL,
    total_amount DECIMAL(15,2) NOT NULL,
    note VARCHAR(500) NULL,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    completed_at DATETIME(6) NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_orders_code (order_code),
    UNIQUE KEY uk_orders_qr_token (qr_token),
    KEY idx_orders_user_created (user_id, created_at),
    KEY idx_orders_status_reserved (status, reserved_until),
    CONSTRAINT fk_orders_user FOREIGN KEY (user_id) REFERENCES users(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS order_items (
    id BIGINT NOT NULL AUTO_INCREMENT,
    order_id BIGINT NOT NULL,
    book_id BIGINT NOT NULL,
    isbn VARCHAR(20) NOT NULL,
    title VARCHAR(255) NOT NULL,
    unit_price DECIMAL(15,2) NOT NULL,
    quantity INT NOT NULL,
    line_total DECIMAL(15,2) NOT NULL,
    PRIMARY KEY (id),
    KEY idx_order_items_order (order_id),
    CONSTRAINT fk_order_items_order FOREIGN KEY (order_id) REFERENCES orders(id),
    CONSTRAINT fk_order_items_book FOREIGN KEY (book_id) REFERENCES books(id),
    CONSTRAINT chk_order_items_quantity CHECK (quantity > 0)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS stock_reservations (
    id BIGINT NOT NULL AUTO_INCREMENT,
    order_id BIGINT NOT NULL,
    status VARCHAR(20) NOT NULL,
    expires_at DATETIME(6) NOT NULL,
    created_at DATETIME(6) NOT NULL,
    released_at DATETIME(6) NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_stock_reservation_order (order_id),
    KEY idx_stock_reservation_expiry (status, expires_at),
    CONSTRAINT fk_stock_reservation_order FOREIGN KEY (order_id) REFERENCES orders(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS payments (
    id BIGINT NOT NULL AUTO_INCREMENT,
    order_id BIGINT NOT NULL,
    amount DECIMAL(15,2) NOT NULL,
    method VARCHAR(30) NOT NULL,
    status VARCHAR(20) NOT NULL,
    reference_code VARCHAR(100) NULL,
    paid_at DATETIME(6) NULL,
    created_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    KEY idx_payments_order (order_id),
    CONSTRAINT fk_payments_order FOREIGN KEY (order_id) REFERENCES orders(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS invoices (
    id BIGINT NOT NULL AUTO_INCREMENT,
    order_id BIGINT NOT NULL,
    invoice_code VARCHAR(32) NOT NULL,
    issued_at DATETIME(6) NOT NULL,
    total_amount DECIMAL(15,2) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_invoices_order (order_id),
    UNIQUE KEY uk_invoices_code (invoice_code),
    CONSTRAINT fk_invoices_order FOREIGN KEY (order_id) REFERENCES orders(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS inventory_transactions (
    id BIGINT NOT NULL AUTO_INCREMENT,
    book_id BIGINT NOT NULL,
    order_id BIGINT NULL,
    type VARCHAR(30) NOT NULL,
    on_hand_change INT NOT NULL DEFAULT 0,
    reserved_change INT NOT NULL DEFAULT 0,
    reason VARCHAR(255) NOT NULL,
    performed_by BIGINT NULL,
    created_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    KEY idx_inventory_book_created (book_id, created_at),
    CONSTRAINT fk_inventory_book FOREIGN KEY (book_id) REFERENCES books(id),
    CONSTRAINT fk_inventory_order FOREIGN KEY (order_id) REFERENCES orders(id),
    CONSTRAINT fk_inventory_user FOREIGN KEY (performed_by) REFERENCES users(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS returns (
    id BIGINT NOT NULL AUTO_INCREMENT,
    order_id BIGINT NOT NULL,
    reason VARCHAR(500) NOT NULL,
    refund_amount DECIMAL(15,2) NOT NULL,
    status VARCHAR(20) NOT NULL,
    created_by BIGINT NOT NULL,
    created_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_returns_order FOREIGN KEY (order_id) REFERENCES orders(id),
    CONSTRAINT fk_returns_user FOREIGN KEY (created_by) REFERENCES users(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS audit_logs (
    id BIGINT NOT NULL AUTO_INCREMENT,
    actor_id BIGINT NULL,
    action VARCHAR(100) NOT NULL,
    entity_type VARCHAR(80) NOT NULL,
    entity_id VARCHAR(80) NULL,
    details VARCHAR(1000) NULL,
    created_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    KEY idx_audit_created (created_at),
    KEY idx_audit_actor (actor_id),
    CONSTRAINT fk_audit_actor FOREIGN KEY (actor_id) REFERENCES users(id)
) ENGINE=InnoDB;

INSERT INTO books (
    isbn, title, author, category, publisher, description, image_url,
    price, stock_on_hand, stock_reserved, active, version, created_at, updated_at
) VALUES
    ('9786043654372', 'Nha Gia Kim', 'Paulo Coelho', 'Van hoc', 'NXB Hoi Nha Van',
     'Cau chuyen ve hanh trinh theo duoi uoc mo va kho bau cua chinh minh.', NULL,
     79000, 20, 0, TRUE, 0, NOW(6), NOW(6)),
    ('9786041190407', 'Dac Nhan Tam', 'Dale Carnegie', 'Ky nang song', 'NXB Tong Hop TP.HCM',
     'Nhung nguyen tac nen tang trong giao tiep va ung xu.', NULL,
     86000, 15, 0, TRUE, 0, NOW(6), NOW(6)),
    ('9786044772075', 'Tuoi Tre Dang Gia Bao Nhieu', 'Rosie Nguyen', 'Ky nang song', 'NXB Hoi Nha Van',
     'Goi y cho nguoi tre ve hoc tap, trai nghiem va phat trien ban than.', NULL,
     90000, 12, 0, TRUE, 0, NOW(6), NOW(6)),
    ('9786042210012', 'Lap Trinh Java Can Ban', 'Nguyen Van A', 'Cong nghe', 'NXB Bach Khoa',
     'Nhap mon Java, lap trinh huong doi tuong va xay dung ung dung co ban.', NULL,
     125000, 18, 0, TRUE, 0, NOW(6), NOW(6)),
    ('9786042210029', 'Clean Code Thuc Hanh', 'Robert C. Martin', 'Cong nghe', 'NXB Cong Thuong',
     'Cac nguyen tac viet ma ro rang, de bao tri va de mo rong.', NULL,
     168000, 10, 0, TRUE, 0, NOW(6), NOW(6)),
    ('9786042210036', 'Tu Duy Nhanh Va Cham', 'Daniel Kahneman', 'Tam ly', 'NXB The Gioi',
     'Gioi thieu hai he thong tu duy va cach con nguoi ra quyet dinh.', NULL,
     179000, 14, 0, TRUE, 0, NOW(6), NOW(6)),
    ('9786042210043', 'Tam Ly Hoc Dam Dong', 'Gustave Le Bon', 'Tam ly', 'NXB Tri Thuc',
     'Phan tich hanh vi dam dong va tac dong cua tam ly tap the.', NULL,
     99000, 16, 0, TRUE, 0, NOW(6), NOW(6)),
    ('9786042210050', 'Lich Su Viet Nam Bang Tranh', 'Nhieu tac gia', 'Lich su', 'NXB Kim Dong',
     'Nhung cot moc lich su Viet Nam duoc trinh bay ngan gon va de tiep can.', NULL,
     120000, 20, 0, TRUE, 0, NOW(6), NOW(6)),
    ('9786042210067', 'The Gioi Trong Chien Tranh Lanh', 'John Lewis Gaddis', 'Lich su', 'NXB The Gioi',
     'Tong quan ve cac bien dong chinh tri, xa hoi trong thoi ky Chien tranh Lanh.', NULL,
     155000, 9, 0, TRUE, 0, NOW(6), NOW(6)),
    ('9786042210074', 'Su Luoc Ve Thoi Gian', 'Stephen Hawking', 'Khoa hoc', 'NXB Tre',
     'Giai thich cac khai niem ve vu tru, thoi gian va vat ly hien dai.', NULL,
     135000, 11, 0, TRUE, 0, NOW(6), NOW(6)),
    ('9786042210081', 'Nguon Goc Cac Loai', 'Charles Darwin', 'Khoa hoc', 'NXB Khoa Hoc Tu Nhien',
     'Tac pham kinh dien ve tien hoa va chon loc tu nhien.', NULL,
     149000, 8, 0, TRUE, 0, NOW(6), NOW(6)),
    ('9786042210098', 'Cha Giau Cha Ngheo', 'Robert T. Kiyosaki', 'Tai chinh', 'NXB Tre',
     'Tu duy tai chinh ca nhan va cach xay dung tai san.', NULL,
     119000, 22, 0, TRUE, 0, NOW(6), NOW(6)),
    ('9786042210104', 'Nguoi Giau Co Nhat Thanh Babylon', 'George S. Clason', 'Tai chinh', 'NXB Tong Hop TP.HCM',
     'Nhung bai hoc quan ly tien bac qua cac cau chuyen ngan gon.', NULL,
     88000, 17, 0, TRUE, 0, NOW(6), NOW(6)),
    ('9786042210111', 'Khoi Nghiep Tinh Gon', 'Eric Ries', 'Kinh doanh', 'NXB Lao Dong',
     'Phuong phap xay dung san pham, kiem chung thi truong va tang truong startup.', NULL,
     159000, 13, 0, TRUE, 0, NOW(6), NOW(6)),
    ('9786042210128', 'Bi Mat Tu Duy Trieu Phu', 'T. Harv Eker', 'Kinh doanh', 'NXB Tong Hop TP.HCM',
     'Goc nhin ve tu duy, thoi quen va ky luat tai chinh trong kinh doanh.', NULL,
     108000, 19, 0, TRUE, 0, NOW(6), NOW(6)),
    ('9786042210135', 'Harry Potter Va Hon Da Phu Thuy', 'J. K. Rowling', 'Thieu nhi', 'NXB Tre',
     'Cau chuyen phieu luu dau tien cua Harry Potter tai truong phu thuy.', NULL,
     150000, 12, 0, TRUE, 0, NOW(6), NOW(6)),
    ('9786042210142', 'De Men Phieu Luu Ky', 'To Hoai', 'Thieu nhi', 'NXB Kim Dong',
     'Tac pham thieu nhi kinh dien ve hanh trinh truong thanh va tinh ban.', NULL,
     76000, 24, 0, TRUE, 0, NOW(6), NOW(6)),
    ('9786042210159', 'Tham Tu Lung Danh Conan Tap 1', 'Gosho Aoyama', 'Truyen tranh', 'NXB Kim Dong',
     'Tap truyen tranh trinh tham mo dau hanh trinh pha an cua Conan.', NULL,
     25000, 35, 0, TRUE, 0, NOW(6), NOW(6)),
    ('9786042210166', 'Doraemon Tap 1', 'Fujiko F. Fujio', 'Truyen tranh', 'NXB Kim Dong',
     'Nhung cau chuyen vui ve ve Doraemon, Nobita va bao boi tuong lai.', NULL,
     23000, 40, 0, TRUE, 0, NOW(6), NOW(6)),
    ('9786042210173', '5000 Tu Vung Tieng Anh Thong Dung', 'The Windy', 'Ngoai ngu', 'NXB Dai Hoc Quoc Gia',
     'Bo tu vung tieng Anh pho bien theo chu de cho nguoi tu hoc.', NULL,
     95000, 21, 0, TRUE, 0, NOW(6), NOW(6)),
    ('9786042210180', 'English Grammar In Use', 'Raymond Murphy', 'Ngoai ngu', 'Cambridge University Press',
     'Sach ngu phap tieng Anh thuc hanh voi bai tap va vi du ro rang.', NULL,
     210000, 7, 0, TRUE, 0, NOW(6), NOW(6)),
    ('9786042210197', 'An Uong Lanh Manh', 'Michael Greger', 'Suc khoe', 'NXB Y Hoc',
     'Kien thuc ve dinh duong, thoi quen an uong va cham soc suc khoe.', NULL,
     132000, 15, 0, TRUE, 0, NOW(6), NOW(6)),
    ('9786042210203', 'Yoga Cho Moi Nguoi', 'B. K. S. Iyengar', 'Suc khoe', 'NXB Phu Nu',
     'Huong dan cac tu the yoga co ban va cach luyen tap an toan.', NULL,
     118000, 16, 0, TRUE, 0, NOW(6), NOW(6)),
    ('9786042210210', 'Cam Nang Du Lich Viet Nam', 'Nhieu tac gia', 'Du lich', 'NXB The Gioi',
     'Goi y hanh trinh, dia diem va kinh nghiem du lich tai Viet Nam.', NULL,
     99000, 18, 0, TRUE, 0, NOW(6), NOW(6)),
    ('9786042210227', 'Atlas The Gioi', 'National Geographic', 'Dia ly', 'NXB Giao Duc',
     'Ban do, thong tin quoc gia va kien thuc dia ly the gioi.', NULL,
     185000, 6, 0, TRUE, 0, NOW(6), NOW(6))
ON DUPLICATE KEY UPDATE
    title = VALUES(title),
    author = VALUES(author),
    category = VALUES(category),
    publisher = VALUES(publisher),
    price = VALUES(price),
    active = TRUE,
    updated_at = NOW(6);
