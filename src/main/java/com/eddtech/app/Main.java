package com.eddtech.app;

import com.eddtech.ui.ConsoleApp;

public final class Main {
    public static void main(String[] args) {
        AppConfig cfg = new AppConfig();
        new ConsoleApp(cfg).run();
    }
}
