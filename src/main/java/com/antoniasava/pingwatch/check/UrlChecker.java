package com.antoniasava.pingwatch.check;

public interface UrlChecker {

    CheckOutcome check(String url);
}
