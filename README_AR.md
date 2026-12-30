# أسرار المدينة — Minecraft Java Fabric 1.21.10
**الإصدار:** 1.1.0 AI Dialogue Preview  
**البيئة:** Minecraft Java 1.21.10 · Fabric Loader · Fabric API · Java 21.

## الشخصيات
آدم قائد شجاع؛ سيف مرح؛ ليان ذكية؛ رائد خصم غامض؛ والمجهول شخصية سرية.

## ميزات الذكاء في V1.1
- ذكاء محلي يعمل دائماً وبشخصيات وردود مختلفة.
- ذاكرة محفوظة لكل ممثل لآخر ست محادثات ومستوى ثقة بسيط.
- اتصال خارجي اختياري بمزود يدعم تنسيق OpenAI Chat Completions.
- الطلبات الشبكية تعمل خارج خيط اللعبة؛ عند فشل الاتصال يرجع الممثل إلى ذكائه المحلي.
- إجراءات AI محدودة إلى NONE أو FOLLOW أو STOP أو LOOK. لا يستطيع النموذج تنفيذ أوامر Minecraft عشوائية أو تعديل العالم.

## أوامر اللعبة
```
/cast help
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
يرسل /cast ask السؤال إلى أقرب ممثل ضمن 24 بلوك. ويمكن بدء الحديث بالنقر على الشخصية بالزر الأيمن.

## إعداد الذكاء الخارجي
بعد تشغيل المود مرة واحدة، سيتولد الملف:
`config/asrar_cast.json`
عدّله بهذا الشكل مع بيانات مزودك:
```json
{
  "enabled": true,
  "endpointUrl": "https://api.openai.com/v1/chat/completions",
  "apiKey": "PUT_YOUR_PRIVATE_API_KEY_HERE",
  "model": "YOUR_MODEL_ID",
  "timeoutSeconds": 25
}
```
ثم نفّذ `/cast ai reload`.
يمكن استخدام مزود متوافق مع OpenAI Chat Completions. اترك enabled=false أو الحقول فارغة لاستخدام الذكاء المحلي فقط.

**الأمان والتكلفة:** لا تضع مفتاحك داخل ملفات المود أو GitHub ولا ترسله لأي شخص. المفتاح يحفظ في ملف إعدادات محلي على جهازك. خدمات API الخارجية قد تحتاج رصيداً أو دفعاً منفصلاً عن اشتراك ChatGPT. لا يوجد اتصال خارجي افتراضي عند التثبيت.

## التثبيت
1. شغّل Minecraft Java 1.21.10 مع Fabric Loader.
2. ضع Fabric API المطابق داخل مجلد mods.
3. ضع `AsrarAlMadina-Cast-1.1.0.jar` في مجلد mods الخاص بنسخة Batty Mobile 2.
4. افتح عالماً مع الغش أو صلاحية OP، ثم اكتب `/cast spawn all`.

## حدود النسخة التجريبية
الحوار والذاكرة وإجراءات المتابعة/التوقف/النظر متاحة في هذه المرحلة. الإدراك البصري، المشاعر البشرية، نظام حياة مستقل، الأصوات الاصطناعية، مزامنة الشفاه، الكاميرات السينمائية والروتين اليومي المتقدم مراحل لاحقة. اختبر المود بعالم تجريبي واحتفظ بنسخة احتياطية من عوالمك.
