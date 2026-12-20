# المصادر والتراخيص — Third-party notices

## 1) النص القرآني — Tanzil Quran Text (Uthmani), Version 1.1

- المصدر: <https://tanzil.net/download/> — ملف `quran-uthmani.txt` (صيغة `سورة|آية|النص`) وملف
  البيانات الوصفية `quran-data.xml` (أسماء السور، عدد الآيات، بدايات الأجزاء والصفحات).
- الملفات مضمَّنة في `app/src/main/assets/quran/` **كما نُزّلت حرفياً** دون أي تعديل على الرسم العثماني.
  بصمات SHA-256 محفوظة في اختبار `QuranAssetsIntegrityTest` لضمان عدم تغيّر حرف واحد.
- شروط الاستخدام كما وردت في صفحة التنزيل:
  > Permission is granted to copy and distribute verbatim copies of the Quran text provided here,
  > but changing the text is not allowed. The text can be used in any website or application,
  > provided that its source (Tanzil Project) is clearly indicated, and a link is made to tanzil.net
  > to enable users to keep track of changes.
- الالتزام في هذا التطبيق: الإشارة إلى Tanzil Project ورابط tanzil.net في شاشة «عن التطبيق» وفي هذا الملف،
  وعدم تعديل النص إطلاقاً (يُعرض كما هو من الملف، والتطبيع للبحث لا يُخزَّن ولا يُعرض).

## 2) التلاوات — EveryAyah

- المصدر: <https://everyayah.com/> — رابط كل آية:
  `https://everyayah.com/data/<reciter_folder>/<SSS><AAA>.mp3`.
- القرّاء المستخدمون (8): مشاري راشد العفاسي، محمود خليل الحصري، عبد الباسط عبد الصمد (مرتل)،
  عبد الرحمن السديس، ماهر المعيقلي، محمد صديق المنشاوي (مرتل)، سعود الشريم، محمد أيوب.
- الموقع يتيح تحميل الملفات واستخدامها مجاناً، ولم يكن ينشر عند التحقق (ديسمبر ٢٠٢٦) نصاً صريحاً
  لرخصة مستقلة. لذلك: يُشار إلى المصدر داخل التطبيق، ولا يُعاد توزيع ملفات التلاوة داخل المستودع،
  بل تُبثّ من خوادم EveryAyah مباشرة.

## 3) الخط — Amiri Quran

- الخط: `AmiriQuran-Regular.ttf` من مشروع Amiri — <https://github.com/aliftype/amiri>
  (عبر مستودع Google Fonts: `ofl/amiriquran`).
- الرخصة: SIL Open Font License 1.1 — النص الكامل في `app/src/main/assets/quran/OFL-AmiriQuran.txt`.

## 4) كود التطبيق

- رخصة MIT — انظر `LICENSE`. لا تشمل النص القرآني ولا التلاوات ولا الخط.
