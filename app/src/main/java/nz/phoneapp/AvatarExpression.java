package nz.phoneapp;
/** Selects an avatar expression from the response text. Rules are evaluated in priority order. */
final class AvatarExpression {
    private AvatarExpression() {
    }
    static String expressionFor(String s){
        if(s.matches("(?s).*(stop driving|pull over|do not drive|fire risk|dangerous|safety warning).*"))return "serious";
        if(s.matches("(?s).*(overheat|fault|problem|leak|low oil|warning|sorry).*"))return "concerned";
        if(s.matches("(?s).*(joke|haha|hilarious|funny).*"))return "playful";
        if(s.matches("(?s).*(surprising|unexpected|wow).*"))return "surprised";
        if(s.matches("(?s).*(engine|turbo|brake|coolant|mechanic|battery|gearbox).*"))return "mechanic";
        if(s.matches("(?s).*(take a break|feeling tired|fatigue|sleepy|rest stop).*"))return "tired";
        if(s.matches("(?s).*(here for you|take care|understand how|hope you feel|support you).*"))return "caring";
        if(s.matches("(?s).*(confirmed|sorted|problem solved|fixed|ready to go).*"))return "confident";
        if(s.matches("(?s).*(great|excellent|happy|glad|well done|thank you).*"))return "happy";
        return "calm";
    }
}
