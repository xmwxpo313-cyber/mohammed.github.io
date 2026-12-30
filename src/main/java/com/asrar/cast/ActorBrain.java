package com.asrar.cast;

import java.util.Locale;

public final class ActorBrain {
    private ActorBrain() {}

    public static String persona(AsrarActor actor) {
        if (actor.isAdam()) return "آدم: قائد شجاع وهادئ، يفكر قبل التصرف ويحمي أصدقاءه. يتكلم بلهجة عراقية طبيعية.";
        if (actor.isSaif()) return "سيف: صديق مرح وكوميدي، وفيّ لكنه يتوتر من الوحوش ويطلق نكاتاً خفيفة.";
        if (actor.isLayan()) return "ليان: ذكية وملاحِظة وشجاعة، تحلل المواقف ولا تتسرع.";
        if (actor.isRaed()) return "رائد: خصم ذكي وبارد الأعصاب، غامض ويخفي نواياه.";
        return "المجهول: شخصية غامضة وقليلة الكلام، تعرف شيئاً عن أسرار المدينة.";
    }

    public static AiReply offline(AsrarActor actor, String playerName, String message) {
        String input = message == null ? "" : message.toLowerCase(Locale.ROOT);
        AiReply.Action action = AiReply.Action.NONE;
        AiReply.Mood mood = AiReply.Mood.CALM;
        int trustDelta = 0;
        String answer;

        if (containsAny(input, "اتبعني", "تعال وياي", "تعال معي", "follow me")) {
            action = AiReply.Action.FOLLOW;
            mood = actor.isSaif() ? AiReply.Mood.HAPPY : AiReply.Mood.CALM;
            answer = actor.isSaif() ? "حاضر! بس لا تخليني أركض وراك طول اليوم!" : "تمام، راح أبقى قريب منك.";
        } else if (containsAny(input, "توقف", "ابقى هنا", "خليك هنا", "stay")) {
            action = AiReply.Action.STOP;
            answer = "حاضر، أبقى هنا وأنتبه للمكان.";
        } else if (containsAny(input, "مرحبا", "هلا", "السلام", "اهلا", "أهلا", "hello", "hi")) {
            mood = AiReply.Mood.HAPPY;
            answer = actor.isRaed() ? "أهلاً... لم أتوقع رؤيتك هنا."
                    : actor.isUnknown() ? "أعرف صوتك... لكن هل تعرف من أنا؟"
                    : "هلا " + playerName + "! شلونك؟";
        } else if (containsAny(input, "خطر", "وحش", "زومبي", "كريبر", "monster", "danger")) {
            action = AiReply.Action.LOOK;
            mood = actor.isSaif() ? AiReply.Mood.AFRAID : AiReply.Mood.CURIOUS;
            answer = actor.isSaif() ? "وينه؟! لا تكلي كريبر، خل نبتعد عنه!"
                    : "انتبه، خلينا نراقب المكان ونتصرف بحذر.";
        } else if (containsAny(input, "من أنت", "منو انت", "اسمك", "who are you")) {
            mood = AiReply.Mood.CURIOUS;
            answer = actor.isUnknown() ? "اسمي مو مهم... المهم شنو اللي مخفي تحت هالمدينة."
                    : "آني " + actor.getRoleName() + ". تگدر تعتمد عليّ.";
        } else if (containsAny(input, "شكرا", "شكراً", "ممتاز", "بطل", "good")) {
            mood = AiReply.Mood.HAPPY;
            trustDelta = 1;
            answer = actor.isSaif() ? "تدلل! أخيراً واحد يقدّر جهودي!" : "تسلم، هذا من طيبك.";
        } else if (actor.isRaed()) {
            mood = AiReply.Mood.ANGRY;
            answer = "لا تستعجل بالحكم يا " + playerName + "... مو كل حقيقة لازم تنكشف.";
        } else if (actor.isLayan()) {
            mood = AiReply.Mood.CURIOUS;
            answer = "خل نراجع التفاصيل أولاً. كلامك يفتح احتمال جديد، بس نحتاج دليل.";
        } else if (actor.isSaif()) {
            mood = AiReply.Mood.HAPPY;
            answer = "يعني هسه شنسوي؟ آني وياك، بس خل الخطة ما بيها كريبرات!";
        } else if (actor.isUnknown()) {
            mood = AiReply.Mood.SAD;
            answer = "كل سؤال يقربك من السر... ويبعدك عن الأمان.";
        } else {
            mood = AiReply.Mood.CALM;
            answer = "فهمت عليك. خل نفكر بخطوة ذكية ونشوف شنو يصير.";
        }
        return new AiReply(answer, action, mood, trustDelta);
    }

    private static boolean containsAny(String text, String... needles) {
        for (String needle : needles) if (text.contains(needle)) return true;
        return false;
    }
}
