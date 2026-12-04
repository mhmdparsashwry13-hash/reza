ساخت مود با GitHub (بدون نصب Java و Forge)

1) در github.com ثبت‌نام کن (رایگان).
2) روی + بالای صفحه > New repository بزن. یک اسم بنویس (مثلا lostfilm)، Public را بزن، Create repository.
3) روی «uploading an existing file» بزن. همه‌ی فایل‌ها و پوشه‌های داخل LostTempleMod را بکش داخل صفحه
   (پوشه‌ی src و فایل‌های build.gradle و gradle.properties و پوشه‌ی .github).
   اگر پوشه‌ی .github دیده نشد: Add file > Create new file، اسمش را دقیقا
   .github/workflows/build.yml بنویس و محتوای فایل build.yml را داخلش بچسبان.
4) پایین صفحه Commit changes را بزن.
5) روی تب Actions بزن. بعد از ۳ تا ۸ دقیقه یک تیک سبز می‌آید.
6) روی آن بزن، پایین صفحه در بخش Artifacts روی lostfilm-mod کلیک کن تا zip دانلود شود.
7) داخل zip فایل JAR هست. آن را در %appdata%\.minecraft\mods بگذار.
