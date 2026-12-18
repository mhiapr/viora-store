# اتوماسیون n8n

این پوشه، فایل‌های گردش‌کار (workflow) سکوی فروشگاه را نگه می‌دارد. هر فایل JSON یک گردش‌کار مستقل n8n است که با `n8n import:workflow --separate` قابل ایمپورت است.

## ایمپورت

در اجرای Docker Compose سرویس `n8n-import` به‌صورت خودکار همه گردش‌کارها را ایمپورت می‌کند و پس از آن سرویس `n8n` بالا می‌آید. برای ایمپورت دستی:

```
n8n import:workflow --separate --input=./n8n/workflows
```

همه گردش‌کارها برای فراخوانی سرویس‌های داخلی سکوی فروشگاه، هدر `X-N8N-Secret` را از متغیر محیطی `N8N_SHARED_SECRET` می‌خوانند. مقدار این متغیر باید با مقدار `N8N_SHARED_SECRET` سرویس بک‌اند یکسان باشد.

## گردش‌کارها

### ai-content-generation.json
هر ۶ ساعت لیست محصولات را از `GET /api/integrations/n8n/products` می‌خواند، محصولات بدون توضیح را انتخاب می‌کند، با `POST /api/ai/description` متن تولید می‌کند و با `POST /api/integrations/n8n/products/{id}/description` آن را ذخیره می‌کند.

### auto-reply-customer.json
وب‌هوک `POST /webhook/customer-question` را باز می‌کند، پرسش مشتری را به `POST /api/ai/chat` می‌فرستد و پاسخ دستیار را برمی‌گرداند. برای اتصال چت بیرونی یا کانال پشتیبانی استفاده می‌شود.

### daily-sales-report.json
هر ۲۴ ساعت شاخص‌های داشبورد را از `GET /api/integrations/n8n/dashboard` می‌خواند، متن گزارش فارسی می‌سازد و با `POST /api/integrations/n8n/report` ثبت می‌کند.

### low-stock-alert.json
هر ۳۰ دقیقه `GET /api/integrations/n8n/low-stock` را می‌خواند و در صورت وجود کالای کم‌موجود، متن هشدار را با `POST /api/integrations/n8n/report` ثبت می‌کند.

### order-placed-email.json
با وب‌هوک `POST /webhook/order-placed` رویداد ثبت سفارش را از بک‌اند می‌گیرد، پیام فارسی می‌سازد و در سامانه ثبت می‌کند.

### order-paid-notification.json
با وب‌هوک `POST /webhook/order-paid` رویداد پرداخت موفق را می‌گیرد، پیام فارسی می‌سازد و در سامانه ثبت می‌کند.

## اتصال بک‌اند به n8n

بک‌اند رویدادهای سفارش را با `N8nWebhookForwarder` به آدرس‌های `app.n8n.webhook-base-url/order-placed` و `/order-paid` می‌فرستد. برای فعال شدن این ارسال باید `N8N_ENABLED=true` باشد.

## صحت‌سنجی فایل‌ها

برای اطمینان از سالم بودن فایل‌های گردش‌کار می‌توانید هش SHA-256 آن‌ها را با مانیفست مقایسه کنید:

```
cd n8n/workflows
sha256sum -c ../manifest.sha256
```

در ویندوز:

```
Get-FileHash n8n\workflows\*.json -Algorithm SHA256
```
