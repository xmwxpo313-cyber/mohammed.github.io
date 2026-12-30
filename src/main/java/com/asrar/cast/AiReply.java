package com.asrar.cast;

public record AiReply(String say, Action action, Mood mood, int trustDelta) {
    public enum Action { NONE, FOLLOW, STOP, LOOK }
    public enum Mood { CALM, HAPPY, AFRAID, ANGRY, CURIOUS, SAD }

    public AiReply(String say, Action action) {
        this(say, action, Mood.CALM, 0);
    }

    public AiReply {
        if (say == null || say.isBlank()) say = "خل نفكر بالموضوع شوي.";
        say = say.replace('\n', ' ').replace('\r', ' ').trim();
        if (say.length() > 240) say = say.substring(0, 237) + "...";
        if (action == null) action = Action.NONE;
        if (mood == null) mood = Mood.CALM;
        trustDelta = Math.max(-1, Math.min(1, trustDelta));
    }
}
