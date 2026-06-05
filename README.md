# Bookstore Manager

Bookstore Manager la ung dung quan ly nha sach noi bo. He thong cho phep khach
hang xem sach, them vao gio, tao don giu hang va den cua hang thanh toan tai
quay. Admin quan ly sach, don hang, ban hang tai quay va theo doi lich su thao
tac.

Ung dung khong xu ly thanh toan online, giao hang hoac van chuyen.

## Chuc nang chinh

- Khach hang dang ky, dang nhap, tim sach va xem chi tiet sach.
- Khach hang tao don giu sach, he thong giu ton kho trong thoi gian cau hinh.
- Don hang co ma don va QR de admin tra cuu khi khach den nhan sach.
- Admin quan ly sach, cap nhat ton kho, xu ly don hang va ban hang POS tai quay.
- He thong ghi audit log cho cac thao tac nghiep vu quan trong.

## Cong nghe

- Java 21
- Spring Boot 3.5
- Spring MVC, Thymeleaf
- Spring Security
- Spring Data JPA
- MySQL/MariaDB
- ZXing de tao QR code
- Maven

## Cau truc thu muc

- `src/main/java`: ma nguon Java theo cac lop controller, service, repository,
  model va viewmodel.
- `src/main/resources/templates`: giao dien Thymeleaf.
- `src/main/resources/static`: CSS va tai nguyen tinh.
- `src/main/resources/db/bookstore_manager.sql`: schema va du lieu sach mau.
- `deploy/apache`: cau hinh Apache reverse proxy mau.
- `docs`: tai lieu flow nghiep vu va anh minh hoa.
- `src/main/resources/static/images/logo`: thu muc de dan/paste anh logo.
- `src/main/resources/static/images/book-covers`: thu muc luu anh bia sach.

## Thu muc logo

Hay dat file logo vao:

```text
src/main/resources/static/images/logo
```

Khi can dung logo trong giao dien, duong dan public se co dang:

```text
/images/logo/ten-file-logo.png
```

## Anh bia sach

Trong man hinh Admin > Quan ly sach > Them/Chinh sua, co the chon file anh bia
dinh dang JPG hoac PNG. Ung dung se tu resize/crop anh ve kich thuoc bia sach,
luu file JPG vao thu muc source cua du an:

```text
src/main/resources/static/images/book-covers
```

Database chi luu duong dan public trong cot `image_url`, vi du:

```text
/images/book-covers/ten-sach-uuid.jpg
```

Neu muon may khac tai du an ve co san anh bia, hay commit cac file anh trong
thu muc nay cung source code.

## Cau hinh

Tao bien moi truong dua theo file `.env.example` hoac cau hinh truc tiep trong
he dieu hanh:

- `DB_URL`: URL ket noi MySQL/MariaDB.
- `DB_USERNAME`: tai khoan database.
- `DB_PASSWORD`: mat khau database.
- `ADMIN_EMAIL`: email admin mac dinh.
- `ADMIN_PASSWORD`: mat khau admin mac dinh.
- `ADMIN_NAME`: ten hien thi cua admin.
- `ADMIN_BOOTSTRAP_ENABLED`: bat/tat tao admin tu dong.

Mac dinh ung dung ket noi database:

```text
jdbc:mariadb://localhost:3306/bookstore_manager
```

## Tai khoan admin

Tai khoan admin mac dinh duoc tao khi ung dung khoi dong neu chua ton tai trong
database:

```text
Email: admin@bookstore.local
Mat khau: Admin@123
```

Nen doi `ADMIN_PASSWORD` truoc khi dung ngoai moi truong phat trien.

## Chay du an

Yeu cau:

- Java 21
- Maven
- MySQL/MariaDB dang chay tai `localhost:3306`

Chay ung dung:

```powershell
mvn spring-boot:run
```

Ung dung mac dinh chay tai:

```text
http://127.0.0.1:8080
```

Neu dung Apache reverse proxy, cau hinh mau nam tai:

```text
deploy/apache/bookstore-manager.conf
```

## Kiem thu va build

Chay test:

```powershell
mvn test
```

Build jar:

```powershell
mvn clean package
```

Sau khi build, Maven tao thu muc `target/`. Thu muc nay la file sinh ra va da
duoc ignore trong Git.


