<div dir="rtl">

# مدیریت کارها (To-Do Manager)

برنامهٔ خط فرمان برای مدیریت فهرست‌ها و کارهای شخصی، با جاوا و ذخیره‌سازی درون‌حافظه‌ای.

**کیانا ارشادی — ۴۰۱۱۳۴۰۴**

## پیش‌نیاز

- JDK 17 یا جدیدتر
- Maven 3.8 یا جدیدتر (در IntelliJ IDEA نصب جداگانه لازم نیست)

## ساخت و اجرا

</div>

```bash
mvn clean package
java -jar target/todo-manager.jar
```

<div dir="rtl">

در IntelliJ IDEA کلاس `ir.aut.todo.app.Main` را اجرا کنید.

ورودی و خروجی برنامه UTF-8 است. اگر متن فارسی در ترمینال ویندوز درست دیده نمی‌شود، پیش از اجرا دستور `chcp 65001` را بزنید یا برنامه را از IntelliJ اجرا کنید.

## امکانات

| بخش | داستان‌های کاربری |
|---|---|
| حساب کاربری | ۱. ثبت‌نام، ۲. ورود، ۳. خروج |
| فهرست‌ها | ۴. ایجاد، ۵. مشاهده، ۶. حذف |
| کارها | ۷. افزودن، ۸. مشاهده، ۹. ویرایش، ۱۰. تغییر وضعیت، ۱۱. حذف، ۱۲. کارهای عقب‌افتاده |

- تاریخ‌ها میلادی و به شکل `YYYY-MM-DD` هستند.
- با بسته شدن برنامه، همهٔ داده‌ها پاک می‌شوند.
- رمز عبور هنگام تایپ در ترمینال دیده می‌شود، ولی فقط هش آن ذخیره می‌شود.

## ساختار پروژه

</div>

```text
src/main/java/ir/aut/todo
├── app                  startup: Main, AppConfig
├── cli                  menus, input and output
├── service              use cases and access rules
├── repository           repository interfaces
│   └── memory           in-memory implementations
├── model                entities and value objects
└── exception            error types
src/test
├── java                 unit, behavior and architecture tests
└── resources/behavior   input and expected output of each user story
docs
├── domain               domain stories and domain model
├── uml                  UML diagrams
├── architecture.md      responsibilities and repository contracts
└── report.pdf           final report
```

<div dir="rtl">

فایل اصلی هر نمودار با پسوند `.puml` کنار تصویر آن قرار دارد و با PlantUML باز می‌شود. فونت نمودارها Vazirmatn است.

## آزمون‌ها

</div>

```bash
mvn test
```

<div dir="rtl">

`BehaviorTest` خروجی هر ۱۲ داستان را با خروجی ثبت‌شده از نسخهٔ اولیه (برچسب `v1.0`) مقایسه می‌کند.

برای دیدن اجرای کامل یک داستان، کلاس `ScenarioRunner` را با شمارهٔ داستان به عنوان آرگومان اجرا کنید. مثلاً آرگومان `12` کارهای عقب‌افتاده را با جلو بردن تاریخ نشان می‌دهد.

</div>
