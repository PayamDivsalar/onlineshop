# گزارش بازطراحی SOLID — فاز ۲ مرحله ۲

این سند خلاصهٔ تغییرات روی شاخهٔ `feature/solid-refactor` است. هدف: رعایت اصول SOLID بدون تغییر رفتار observable (همهٔ تست‌ها و سناریوی CLI پاس می‌شوند).

## S — Single Responsibility

| قبل | بعد |
|-----|-----|
| `AuthService`: ورود + بازیابی رمز | `AuthService` (ورود/خروج) و `PasswordRecoveryService` |
| `ProductService`: مدیریت کاتالوگ + جستجو/فیلتر | `ProductService` + `ProductSearchService` |
| `PaymentService`: فراخوانی درگاه + تأیید + عوارض جانبی | `PaymentService` + `PaymentProcessor` |
| هر سرویس: منطق + `Map`/`List` درون‌حافظه | سرویس‌ها فقط use case؛ ذخیره در `org.example.repository` |
| `InventoryService.getInventoryOverview` (پروکسی) | حذف؛ فراخوانی مستقیم `ProductService.listAllProducts` |

## O — Open/Closed

- `SortOption`: هر ثابت `Comparator` خود را دارد؛ افزودن مرتب‌سازی جدید بدون تغییر سرویس جستجو.
- `PaymentGateway` / `PasswordHasher`: پیاده‌سازی جدید بدون دست‌زدن به سرویس‌های مصرف‌کننده.
- مخزن‌های in-memory قابل تعویض با JDBC/فایل بدون تغییر منطق سرویس.

## L — Liskov Substitution

- `Sha256PasswordHasher` از قرارداد `PasswordHasher` پیروی می‌کند؛ تست پایهٔ `PasswordHasherContract` برای هر پیاده‌سازی.

## I — Interface Segregation

| نقش | مصرف‌کنندگان |
|-----|------------|
| `UserLookup` | `AuthService`, `PasswordRecoveryService` |
| `CategoryLookup` | `ProductService`, `ProductSearchService` |
| `ProductLookup` | `CartService`, `InventoryService`, `ReviewService` |
| `OrderLookup` | `PaymentService`, `ReviewService` |

منوها و سرویس‌ها به جای کلاس سنگین، فقط نقش موردنیاز را تزریق می‌گیرند.

## D — Dependency Inversion

- `AppContext` تنها جایی است که `InMemory*` و `Sha256PasswordHasher` / `SimulatedPaymentGateway` ساخته می‌شوند.
- سرویس‌ها به `*Repository` و اینترفیس‌های نقش وابسته‌اند، نه به پیاده‌سازی مشخص.

## تست و کیفیت

```bash
mvn -q clean test checkstyle:check
python docs/tools/verify_diagrams.py
```

## نمودارهای UML

نمودارهای CD-09 تا CD-17، CO-02 و اسکریپت `verify_diagrams.py` با کد نهایی هم‌تراز شده‌اند.