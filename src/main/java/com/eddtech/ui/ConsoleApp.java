package com.eddtech.ui;

import com.eddtech.app.AppConfig;

import java.util.Scanner;

public final class ConsoleApp {
    private final AppConfig cfg;

    public ConsoleApp(AppConfig cfg) {
        this.cfg = cfg;
    }

    public void run() {
        System.out.println("=== EDD Technologies Prototype ===");
        Scanner sc = new Scanner(System.in);
        new MenuRouter(cfg, sc).start();
    }
}
