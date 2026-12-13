package nz.phoneapp;
/** Selects an avatar expression from the response text. Rules are evaluated in priority order. */
final class AvatarExpression {
    private static final java.util.regex.Pattern RULE_0=java.util.regex.Pattern.compile("(?s).*(stop driving|pull over|do not drive|fire risk|dangerous|safety warning).*");
    private static final java.util.regex.Pattern RULE_1=java.util.regex.Pattern.compile("(?s).*(overheat|fault|problem|leak|low oil|warning|sorry).*");
    private static final java.util.regex.Pattern RULE_2=java.util.regex.Pattern.compile("(?s).*(joke|haha|hilarious|funny).*");
    private static final java.util.regex.Pattern RULE_3=java.util.regex.Pattern.compile("(?s).*(surprising|unexpected|wow).*");
    private static final java.util.regex.Pattern RULE_4=java.util.regex.Pattern.compile("(?s).*(engine|turbo|brake|coolant|mechanic|battery|gearbox).*");
    private static final java.util.regex.Pattern RULE_5=java.util.regex.Pattern.compile("(?s).*(take a break|feeling tired|fatigue|sleepy|rest stop).*");
    private static final java.util.regex.Pattern RULE_6=java.util.regex.Pattern.compile("(?s).*(here for you|take care|understand how|hope you feel|support you).*");
    private static final java.util.regex.Pattern RULE_7=java.util.regex.Pattern.compile("(?s).*(confirmed|sorted|problem solved|fixed|ready to go).*");
    private static final java.util.regex.Pattern RULE_8=java.util.regex.Pattern.compile("(?s).*(great|excellent|happy|glad|well done|thank you).*");
    private AvatarExpression() {
    }
    static String expressionFor(String s){
        if(RULE_0.matcher(s).matches())return "serious";
        if(RULE_1.matcher(s).matches())return "concerned";
        if(RULE_2.matcher(s).matches())return "playful";
        if(RULE_3.matcher(s).matches())return "surprised";
        if(RULE_4.matcher(s).matches())return "mechanic";
        if(RULE_5.matcher(s).matches())return "tired";
        if(RULE_6.matcher(s).matches())return "caring";
        if(RULE_7.matcher(s).matches())return "confident";
        if(RULE_8.matcher(s).matches())return "happy";
        return "calm";
    }
}
