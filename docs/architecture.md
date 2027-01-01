<div dir="rtl">

# معماری و مسئولیت لایه‌ها

جهت وابستگی‌ها: `cli` ← `service` ← `repository`. لایهٔ `cli` فقط از طریق سرویس به داده‌ها دسترسی دارد و سرویس فقط واسط‌های مخزن را می‌شناسد. همهٔ لایه‌ها از `model` و `exception` استفاده می‌کنند. آزمون `LayerDependencyTest` این قواعد را بررسی می‌کند.

## مسئولیت‌ها برای هر داستان کاربری

| داستان | cli | سرویس | مخزن |
|---|---|---|---|
| ۱. ثبت‌نام | GuestHandler: دریافت نام کاربری و رمز عبور، نمایش نتیجه | AuthService.register: بررسی مقادیر و یکتایی، هش کردن رمز | UserRepository: findByUsername، nextId، save |
| ۲. ورود | GuestHandler: دریافت نام کاربری و رمز عبور، نمایش نتیجه | AuthService.login: تطبیق رمز با هش، شروع نشست | UserRepository: findByUsername |
| ۳. خروج | LogoutHandler: نمایش پیام خروج | AuthService.logout: پایان نشست | — |
| ۴. ایجاد فهرست | TaskListHandler: دریافت نام، نمایش شناسه | TaskListService.createList: بررسی ورود، طول و یکتایی نام | TaskListRepository: findByOwnerIdAndName، nextId، save |
| ۵. مشاهدهٔ فهرست‌ها | TaskListHandler: نمایش سطرها یا پیام نداشتن فهرست | TaskListService.getLists: شمارش کارهای انجام‌نشده | TaskListRepository: findByOwnerId<br>TaskRepository: findByListId |
| ۶. حذف فهرست | TaskListHandler: دریافت شناسه، نمایش نتیجه یا دلیل رد | TaskListService.deleteList: بررسی مالکیت و خالی بودن | TaskListRepository: findById، deleteById<br>TaskRepository: findByListId |
| ۷. افزودن کار | TaskHandler: دریافت مقادیر، تبدیل تاریخ و اولویت | TaskListService.getList و TaskService.addTask: بررسی مالکیت، عنوان و مهلت | TaskListRepository: findById<br>TaskRepository: nextId، save |
| ۸. مشاهدهٔ کارها | TaskHandler: نمایش کارها، «بدون مهلت» یا پیام فهرست خالی | TaskService.getTasks: بررسی مالکیت فهرست | TaskListRepository: findById<br>TaskRepository: findByListId |
| ۹. ویرایش کار | TaskHandler: نمایش مقادیر فعلی، دریافت مقادیر جدید | TaskService.getEditableTask و editTask: بررسی وضعیت و همهٔ مقادیر، ثبت یکجا | TaskListRepository: findById<br>TaskRepository: findById، save |
| ۱۰. تغییر وضعیت | TaskHandler: دریافت شناسه و وضعیت | TaskService.changeStatus: رد وضعیت تکراری | TaskListRepository: findById<br>TaskRepository: findById، save |
| ۱۱. حذف کار | TaskHandler: گرفتن تأیید، نمایش حذف یا انصراف | TaskService.getTask و deleteTask: بررسی مالکیت | TaskListRepository: findById<br>TaskRepository: findById، deleteById |
| ۱۲. کارهای عقب‌افتاده | TaskHandler: نمایش کارها با نام فهرست | TaskService.getOverdueTasks: پالایش و مرتب‌سازی | TaskListRepository: findByOwnerId<br>TaskRepository: findByListId |

## قرارداد مخزن‌ها

قرارداد کامل در Javadoc هر واسط نوشته شده است. خلاصه:

| متد | نتیجه | نتیجهٔ خالی |
|---|---|---|
| UserRepository.nextId / TaskListRepository.nextId / TaskRepository.nextId | شناسهٔ مثبت، صعودی و یکتا؛ شناسهٔ حذف‌شده دوباره استفاده نمی‌شود | — |
| UserRepository.save / TaskListRepository.save / TaskRepository.save | ذخیره یا جایگزینی با همان شناسه | — |
| UserRepository.findByUsername | کاربر با همین نام | Optional.empty() |
| TaskListRepository.findById | فهرست با این شناسه، از هر مالک | Optional.empty() |
| TaskListRepository.findByOwnerId | فهرست‌های یک کاربر به ترتیب شناسه | فهرست خالی |
| TaskListRepository.findByOwnerIdAndName | فهرستِ همین کاربر با همین نام | Optional.empty() |
| TaskRepository.findById | نسخه‌ای مستقل از کار | Optional.empty() |
| TaskRepository.findByListId | کارهای یک فهرست به ترتیب شناسه | فهرست خالی |
| TaskListRepository.deleteById / TaskRepository.deleteById | حذف با شناسه | اگر شناسه نباشد، کاری انجام نمی‌شود |

اگر خودِ دسترسی به داده‌ها شکست بخورد، همهٔ متدها `DataAccessException` پرتاب می‌کنند. بنابراین «پیدا نشد» و «نمی‌دانیم وجود دارد یا نه» با هم اشتباه نمی‌شوند.

## اصول SOLID

| اصل | رعایت در پروژه |
|---|---|
| S — تک‌مسئولیتی | سرویس واحد نسخهٔ اولیه به AuthService، TaskListService و TaskService تقسیم شد. هش کردن رمز، نشست، خواندن ورودی و تبدیل متن هم کلاس‌های جدا دارند. |
| O — باز/بسته | گزینهٔ تازهٔ منو با یک پیاده‌سازی جدید از MenuSection و ثبت آن در AppConfig اضافه می‌شود؛ ConsoleApp تغییر نمی‌کند. |
| L — جانشینی لیسکوف | هر پیاده‌سازی مخزن باید قرارداد واسط را رعایت کند: نتیجهٔ خالی، ترتیب و مستقل بودن نسخه‌ها. InMemoryRepositoriesTest این قرارداد را می‌آزماید. |
| I — تفکیک واسط‌ها | برای هر موجودیت یک واسط مخزن کوچک وجود دارد. سرویس‌های فهرست و کار فقط CurrentUser را می‌بینند و نمی‌توانند نشست را شروع یا تمام کنند. |
| D — وارونگی وابستگی | سرویس‌ها به واسط‌های مخزن، CurrentUser و PasswordHasher وابسته‌اند و آن‌ها را از سازنده می‌گیرند. فقط AppConfig پیاده‌سازی‌ها را می‌شناسد. |

</div>
