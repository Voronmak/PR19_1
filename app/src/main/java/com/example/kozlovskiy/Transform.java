package com.example.kozlovskiy;

public class Transform {

    public static int parseIntOrDefault(String whatParse, int defaultValue) {
        int parse;
        try {
            parse = Integer.parseInt(whatParse);
        } catch (NumberFormatException exception) {
            parse = defaultValue;
        }
        return parse;
    }
}
