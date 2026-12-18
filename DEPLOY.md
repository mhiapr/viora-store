# راهنمای انتشار روی سرور واقعی

این سند مراحل بالا آوردن پروژه روی یک سرور ابری با دامنه واقعی را توضیح می‌دهد تا سایت بدون نیاز به روشن‌بودن سیستم شخصی همیشه در دسترس باشد.

## پیش‌نیازهایی که فقط صاحب پروژه می‌تواند تهیه کند

1. **سرور (VPS)**: Ubuntu 22.04 یا 24.04 با حداقل ۴ گیگابایت رم و ۲ هسته CPU. Oracle Free حداقل ۲ گیگ رم می‌خواهد؛ برای راحتی ۴ تا ۸ گیگ توصیه می‌شود.
2. **دامنه**: مثلاً `myshop.ir` از ایرنیک یا یک ثبت‌کننده بین‌المللی.
3. **رکورد DNS**: رکورد `A` برای دامنه و `www` که به IP سرور اشاره کند.
4. **کلیدهای سرویس‌ها** (اختیاری): `LLM_API_KEY` برای دستیار هوشمند، `IMAGE_API_KEY` برای پرو مجازی، و اطلاعات درگاه پیامک.

## معماری استقرار

```
اینترنت → nginx (فرانت، 80/443) → backend (Spring Boot، 8080 داخلی) → Oracle (1521 داخلی)
```

همه سرویس‌ها با `docker-compose.prod.yml` بالا می‌آیند و فقط پورت ۸۰/۴۴۳ به بیرون باز است.

## مرحله ۱: آماده‌سازی سرور

```bash
ssh root@SERVER_IP
apt update && apt upgrade -y
apt install -y docker.io docker-compose-plugin git
systemctl enable --now docker
```

## مرحله ۲: گرفتن کد

```bash
git clone https://github.com/mhiapr/viora-store.git /opt/ecommerce
cd /opt/ecommerce
```

## مرحله ۳: تنظیم متغیرهای محیطی

```bash
cp .env.prod.example .env.prod
nano .env.prod
```

- رمزها را با رشته‌های قوی جایگزین کنید.
- رمزها نباید کاراکتر `&` داشته باشند (در اسکریپت SQL مشکل ایجاد می‌کند).
- `JWT_SECRET` حداقل ۳۲ بایت باشد.
- برای دموی عمومی `DEMO_SEED=true` بگذارید تا محصولات نمونه ساخته شوند.
- `IAM_EXPOSE_OTP=false` باشد تا کد تأیید در پاسخ API برنگردد.

## مرحله ۴: بالا آوردن سرویس‌ها

```bash
docker compose --env-file .env.prod -f docker-compose.prod.yml up -d --build
```

ترتیب اجرا خودکار است:

1. `oracle` بالا می‌آید و healthy می‌شود.
2. `db-bootstrap` کاربران schema و کاربر migration را می‌سازد.
3. `migrator` همه جدول‌ها را می‌سازد.
4. `db-grant` دسترسی DML را به کاربر runtime می‌دهد.
5. `backend` و `frontend` بالا می‌آیند.

بررسی وضعیت:

```bash
docker compose --env-file .env.prod -f docker-compose.prod.yml ps
docker compose --env-file .env.prod -f docker-compose.prod.yml logs -f backend
curl -s http://localhost/actuator/health
```

باید `{"status":"UP"}` ببینید. سایت روی `http://SERVER_IP` باز می‌شود.

## مرحله ۵: اتصال دامنه و HTTPS

### گزینه الف: Caddy (ساده‌ترین، SSL خودکار)

```bash
apt install -y caddy
```

فایل `/etc/caddy/Caddyfile`:

```
myshop.ir, www.myshop.ir {
    reverse_proxy localhost:8081
}
```

در این حالت در `.env.prod` مقدار `HTTP_PORT=8081` بگذارید و سرویس‌ها را دوباره بالا بیاورید.

```bash
systemctl reload caddy
```

### گزینه ب: Nginx + Certbot

```bash
apt install -y nginx certbot python3-certbot-nginx
```

فایل `/etc/nginx/sites-available/myshop`:

```
server {
    listen 80;
    server_name myshop.ir www.myshop.ir;
    client_max_body_size 8m;
    location / {
        proxy_pass http://127.0.0.1:8081;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-Proto $scheme;
    }
}
```

```bash
ln -s /etc/nginx/sites-available/myshop /etc/nginx/sites-enabled/
nginx -t && systemctl reload nginx
certbot --nginx -d myshop.ir -d www.myshop.ir
```

## مرحله ۶: نگهداری

- **به‌روزرسانی کد**:
  ```bash
  cd /opt/ecommerce
  git pull
  docker compose --env-file .env.prod -f docker-compose.prod.yml up -d --build
  ```
- **پشتیبان‌گیری دیتابیس**:
  ```bash
  docker exec ecommerce-oracle bash -lc '$ORACLE_HOME/bin/expdp system/$ORACLE_SYSTEM_PASSWORD@localhost:1521/FREEPDB1 full=y directory=DATA_PUMP_DIR dumpfile=backup.dmp'
  docker cp ecommerce-oracle:/opt/oracle/admin/FREEPDB1/dpdump/backup.dmp ./backup.dmp
  ```
- فایل‌های آپلود کاربران در volume با نام `media-data` ذخیره می‌شوند.
- موسیقی داخل ایمیج فرانت است؛ برای تغییر آن فایل را در `frontend/public/music/` بگذارید و `--build` بزنید.

## نکته‌های امنیتی

- پورت‌های ۱۵۲۱ (Oracle) و ۸۰۸۰ (بک‌اند) به بیرون باز نیستند؛ فقط ۸۰/۴۴۳ عمومی است.
- رمزها فقط در `.env.prod` روی سرور هستند و در Git نیستند.
- توکن GitHub که در چت قبلی به‌اشتراک گذاشته شد را باطل و دوباره بسازید.
- برای پنل ادمین رمز قوی بگذارید و `ADMIN_PHONE` را تغییر دهید.

## خرید دامنه و هاست در ایران

### نیازمندی واقعی سرور برای این پروژه

| مؤلفه | حداقل | پیشنهادشده |
|---|---|---|
| رم (RAM) | ۴ گیگابایت | ۸ گیگابایت |
| پردازنده | ۲ هسته | ۴ هسته |
| دیسک | ۴۰ گیگابایت SSD | ۸۰ گیگابایت SSD |
| سیستم‌عامل | Ubuntu 22.04 | Ubuntu 24.04 |
| دسترسی | SSH با کاربر root (یا sudo) | همان |

جمع‌بندی مصرف: Oracle Free حدود ۲ گیگابایت، بک‌اند Spring Boot حدود ۱ گیگابایت، فرانت + Nginx + n8n حدود ۱ گیگابایت، و ایمیج‌های داکر حدود ۳ گیگابایت دیسک.

### چرا هاست اشتراکی/cPanel برای این پروژه کافی نیست

1. Oracle Free و Spring Boot دو فرایند همیشه‌رو هستند؛ هاست اشتراکی اجازهٔ اجرای دائمی پروسه نمی‌دهد.
2. نصب Docker و تغییر پیکربندی سرویس‌ها به دسترسی root نیاز دارد و cPanel این دسترسی را نمی‌دهد.
3. رم ۲ گیگابایت فقط برای Oracle Free مصرف می‌شود و جایی برای JVM باقی نمی‌ماند؛ دیسک ۲ گیگابایت هم برای ایمیج‌ها کافی نیست.
4. نتیجه: پلن cPanel را برای این پروژه نگه ندارید و «سرور ابری (VPS/Cloud)» با مشخصات جدول بالا سفارش دهید.

اگر مجبور به استفاده از هاست اشتراکی هستید، تنها راه، تغییر معماری است: دیتابیس MySQL روی هاست و بک‌اند روی یک VPS؛ این حالت هزینهٔ ماهانهٔ بیشتری دارد و پیشنهاد نمی‌شود.

### گام ۱: انتخاب ارائه‌دهنده

| نوع سرویس | گزینه‌های ایرانی | مناسب برای |
|---|---|---|
| سرور ابری (VPS) | پارس‌پک، آروان‌کلاد، لیارا، ایران‌سرور، افرانت | اجرای کامل استک با Docker |
| هاست ابری/Docker | لیارا، پارس‌پک (Cloud)، آروان (Container) | راه‌اندازی بدون مدیریت سرور |
| دامنه | ایرنیک (nic.ir) برای `.ir`؛ پارس‌پک، ایران‌سرور، آروان برای `.com` و `.shop` | آدرس اختصاصی سایت |

برای این پروژه حداقل ۴ گیگابایت رم و ۲ هسته CPU سفارش دهید (Oracle Free و Spring Boot مصرف‌شان بالاست).

### گام ۲: ثبت دامنه

1. در ایرنیک یا نمایندگی مجاز ثبت‌نام کنید و مدارک هویتی را بارگذاری کنید.
2. دامنه را جست‌وجو و ثبت کنید (برای `.ir` مالکیت باید ایرانی باشد).
3. بعد از تأیید، رکورد DNS بسازید:
   - `A myshop.ir → IP سرور`
   - `A www.myshop.ir → IP سرور`
4. تا فعال شدن DNS چند ساعت صبر کنید؛ سپس `nslookup myshop.ir` باید IP درست را نشان دهد.

### گام ۳: اتصال دامنه به پروژه

1. طبق مرحله ۱ تا ۴ همین سند، استک را روی سرور بالا بیاورید.
2. طبق مرحله ۵، Nginx یا Caddy را مقابل سرویس فرانت بگذارید و دامنه را در `server_name` بنویسید.
3. گواهی HTTPS را با `certbot --nginx` بگیرید (روی سرور ایرانی معمولاً بدون مشکل کار می‌کند).
4. برای سرعت بالاتر در ایران، دامنه را به CDN آروان‌کلاد یا پارس‌پک متصل کنید و فقط HTTPS عمومی را باز بگذارید.

### گام ۴: نمایش سریع بدون خرید هاست

اگر می‌خواهید پیش از خرید دامنه، سایت را برای دیگران نشان دهید، موقتاً از تونل استفاده کنید:

```bash
winget install --id Cloudflare.cloudflared
cloudflared tunnel --url http://localhost:5174
```

یک آدرس `https://...trycloudflare.com` می‌گیرید که به سیستم خودتان وصل است. این روش فقط برای دمو است و وقتی سیستم خاموش شود آدرس از کار می‌افتد؛ برای دسترسی همیشگی همان سرور ابری لازم است.

### گام ۵: هزینه‌ها به‌طور تقریبی

- دامنه `.ir`: سالانه چند صد هزار تومان.
- دامنه `.com`: سالانه چند میلیون تومان (بسته به ارائه‌دهنده).
- VPS ایرانی ۴ گیگ: ماهانه حدود چند میلیون تومان.
- هاست ابری Docker: معمولاً ماهانه و بر اساس مصرف منابع.

### گام ۶: کارهایی که فقط با دسترسی شما انجام می‌شود

1. ثبت‌نام و پرداخت در ارائه‌دهنده (نیاز به کارت و مدارک شما).
2. وارد کردن IP سرور و رمز SSH در ترمینال خودتان.
3. تأیید مالکیت دامنه در ایرنیک.

بقیه مراحل (نصب Docker، بالا آوردن استک، تنظیم Nginx و HTTPS) با دستورهای همین سند قابل انجام است.

## اجرای بدون Docker

1. JDK 25 و Maven و Oracle Free را روی سرور نصب کنید.
2. `sql-scripts/security-setup/bootstrap_fresh_database.sql` را اجرا کنید، سپس `mvn -o -q -pl db-migrator exec:java` و بعد `grant_app_privileges.sql`.
3. `mvn -DskipTests package` و سپس `java -jar app-bootstrap/target/app-bootstrap-*.jar` با پروفایل `local` یا `docker`.
4. فرانت را `npm run build` بزنید و خروجی `frontend/dist` را با Nginx سرو کنید؛ `/api/` و `/media/` را به بک‌اند پروکسی کنید (نمونه در `frontend/nginx.conf`).
