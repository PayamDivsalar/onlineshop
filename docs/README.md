# docs/ — مستندات مدل‌سازی UML (فاز ۲)

این پوشه خروجی «مرحله اول: مدل‌سازی معماری سیستم» است: نمودارهای **Class، Object، Activity، Component و Deployment** که از کد واقعی پروژه (`src/main/java`) استخراج شده‌اند. Use Case طبق صورت پروژه الزامی نبود.

## چه چیزی را تحویل بدهم؟ PDF یا MD؟

| | PDF | MD (+ `.puml`) |
|---|---|---|
| تحویل به استاد | **بله — فایل اصلی تحویل** | فایل پشتیبان |
| ظاهر | ثابت و یکسان روی هر دستگاه؛ فونت فارسی تعبیه‌شده؛ نمودارها برداری | به نرم‌افزار نمایش‌دهنده بستگی دارد (راست‌به‌چپ فارسی در بسیاری از نمایشگرها خراب می‌شود) |
| نمودار بزرگ | صفحه مخصوص (افقی) و بزرگ‌نمایی بدون افت کیفیت | به viewer بستگی دارد |
| قابل ویرایش | خیر | بله — ریشه حقیقت برای تغییر بعدی |
| مناسب Git / diff | خیر | بله |

**توصیه:** `System_Modeling_Report.pdf` را تحویل بدهید و `System_Modeling_Report.md` + `diagrams/src/*.puml` را در مخزن نگه دارید. PDF از روی MD ساخته می‌شود، پس همیشه همگام است.

## فهرست فایل‌ها

```
docs/
├─ System_Modeling_Report.pdf        ← گزارش نهایی (تحویل)
├─ System_Modeling_Report.md         ← همان گزارش به‌صورت متن (منبع PDF)
├─ README.md                         ← همین فایل
├─ diagrams/
│  ├─ src/                           ← کد PlantUML (۳۶ نمودار) + _style.iuml (استایل مشترک)
│  │   cd-01 … cd-16   Class
│  │   od-01 … od-04   Object
│  │   ad-01 … ad-12   Activity
│  │   co-01, co-02    Component
│  │   dd-01, dd-02    Deployment
│  └─ img/                           ← خروجی رندرشده: هر نمودار هم .svg (برداری) هم .png
├─ assets/fonts/                     ← فونت وزیرمتن (OFL) برای PDF
└─ tools/
   ├─ render-diagrams.ps1            ← رندر .puml → .svg/.png
   ├─ verify_diagrams.py             ← تطبیق نمودارها با کد Java
   ├─ build_pdf.py, print_pdf.js     ← ساخت PDF از MD
   ├─ style.css                      ← استایل چاپ (RTL، A4، صفحه‌های افقی)
   └─ package.json                   ← puppeteer-core و vazirmatn
```

## نقشه نمودارها

| گروه | شناسه‌ها | موضوع |
|---|---|---|
| Class | CD-1 … CD-16 | لایه‌ها، روابط دامنه، entityها، value objectها، enum/exception، سرویس‌ها، CLI، bootstrap |
| Object | OD-1 … OD-4 | سیم‌کشی `AppContext` و سه تصویر لحظه‌ای از یک سناریوی خرید (S1–S3) |
| Activity | AD-1 … AD-12 | راه‌اندازی، احراز هویت، بازیابی رمز، کاتالوگ، سبد، ثبت سفارش، پرداخت، نقد، موجودی، محصول، سفارش‌ها، پروفایل |
| Component | CO-1, CO-2 | زیرسیستم‌ها و رابط‌ها؛ سرویس‌ها با مخزن‌های درون‌حافظه |
| Deployment | DD-1, DD-2 | اجرای زمان‌اجرا (JVM روی یک ماشین)؛ محیط ساخت و تست (Maven) |

## بازسازی

پیش‌نیازها: JDK 17+ (برای PlantUML)، Python 3.9+ (`pip install markdown pypdf`)، Node 18+، و یک مرورگر Chromium-مبنا (Edge یا Chrome).

```powershell
# ۱) رندر نمودارها (jar پلنت‌یومل اگر نبود خودکار دانلود می‌شود)
powershell -NoProfile -File docs\tools\render-diagrams.ps1            # همه
powershell -NoProfile -File docs\tools\render-diagrams.ps1 -Only ad   # فقط activity

# ۲) تطبیق با کد (باید OK بدهد)
python docs\tools\verify_diagrams.py

# ۳) ساخت PDF (بار اول: npm install خودکار انجام می‌شود)
python docs\tools\build_pdf.py
```

اگر `plantuml.jar` را دستی دارید، مسیرش را با متغیر محیطی `PLANTUML_JAR` بدهید. اگر مرورگر در مسیر استاندارد نبود، متغیر `BROWSER` را به `msedge.exe` یا `chrome.exe` تنظیم کنید.

## قواعد نمودارها

- نمودارها «بازتاب کد» هستند: اگر کد عوض شد، ابتدا `.puml` مربوط را اصلاح کنید، سپس `verify_diagrams.py` و بعد `build_pdf.py`.
- نام‌ها در نمودار انگلیسی و عین کد است؛ توضیح فارسی فقط در گزارش آمده است.
- شرط‌های (guard) نمودارهای فعالیت در خود نمودار گروه‌بندی شده‌اند و جدول‌های گزارش فهرست کامل را می‌دهند.
