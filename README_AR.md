# أسرار المدينة — Minecraft Java Fabric 1.21.10
**الإصدار:** 1.1.2 Gemini + Custom Skin Preview  
**البيئة:** Minecraft Java 1.21.10 · Fabric Loader · Fabric API · Java 21.

## ربط Gemini

**مطلوب:** Fabric API إصدار `0.138.4+1.21.10` مثبت بصورة مستقلة داخل مجلد `mods`؛ هذا المود لا يضمّن Fabric API داخله.
المود يستخدم Gemini Interactions REST API الرسمي:
`POST https://generativelanguage.googleapis.com/v1beta/interactions`
ويبعث المفتاح في ترويسة `x-goog-api-key`، ولا يضعه في رابط الطلب أو ملفات المشروع.

بعد تشغيل المود مرة واحدة سيتولد:
`config/asrar_cast.json`

افتح الملف محلياً على جهازك، وخلي الإعدادات بهذا الشكل. الصق مفتاحك على جهازك فقط في مكان النص الفارغ:

```json
{
  "enabled": true,
  "endpointUrl": "https://generativelanguage.googleapis.com/v1beta/interactions",
  "apiKey": "",
  "model": "gemini-3.8-flash",
  "timeoutSeconds": 30
}
```

لا ترسل المفتاح في المحادثة، ولا ترفعه إلى GitHub، ولا تضعه في صور أو ملفات مشاركة. هذا الملف محلي ويحتوي المفتاح بنص واضح؛ أبقه خاصاً بجهازك. إذا انكشف المفتاح، ألغِه وأنشئ مفتاحاً جديداً من Google AI Studio.

بعد حفظ الملف داخل مجلد اللعبة نفّذ:
`/cast ai reload`
ثم:
`/cast ai status`

## العواطف والثقة
Gemini والذكاء المحلي يحددان حالة عاطفية من ست حالات (هادئ، سعيد، خائف، غاضب، فضولي، حزين) وتغيّراً محدوداً في الثقة (-1 إلى +1 لكل رد). تُحفظ الحالة والثقة داخل NBT الخاص بالممثل وتُعرض الحالة مع الحوار. هذا نظام لعب مبسط وليس محاكاة نفسية بشرية.

## أوامر الممثلين
```
/cast spawn all
/cast spawn adam
/cast spawn saif
/cast spawn layan
/cast spawn raed
/cast spawn unknown
/cast ask <رسالتك>
/cast follow
/cast stop
/cast clear
/cast ai status
/cast ai reload
```
عند فشل الشبكة أو انتهاء المهلة يرجع الممثل إلى الذكاء المحلي. الذاكرة الأخيرة تبقى محلية داخل بيانات الشخصية، وتُرسل كملخص سياقي إلى Gemini عند الحاجة. المود يطلب من Gemini فقط اختيار حوار أو واحدة من أربع نوايا محدودة: NONE أو FOLLOW أو STOP أو LOOK؛ ولا يمنحه تنفيذ أوامر Minecraft عامة أو تعديل العالم مباشرة.

## ملاحظات
- الأشكال تستخدم الآن قوالب Java player skin القياسية 64×64 مع نموذج Biped متحرك.
- استخدام Gemini API قد يكون له حدود مجانية أو تكلفة حسب المشروع والنموذج والبلد؛ تحقق من صفحة Usage وBilling في Google AI Studio قبل الاستخدام.
- النموذج الافتراضي في المثال هو `gemini-3.8-flash`؛ يمكنك تغييره إلى نموذج متاح في حسابك.
- لا يوجد مفتاح API مضمّن في JAR أو GitHub.
- هذه نسخة تجريبية للحوار والذاكرة المحدودة؛ لا تعني بعد وجود حياة ذاتية كاملة أو إدراك بصري أو أصوات ومزامنة شفاه.
- اختبر في عالم جديد أو نسخة احتياطية.

