package com.eddtech.testsupport;

import org.junit.jupiter.api.extension.*;

public final class ConsoleTestReporter implements TestWatcher, BeforeAllCallback, AfterAllCallback {
    private static String display(ExtensionContext context) {
        String cls = context.getTestClass().map(Class::getSimpleName).orElse("<unknown-class>");
        String name = context.getDisplayName();
        return cls + " :: " + name;
    }

    @Override
    public void testSuccessful(ExtensionContext context) {
        System.out.println("✅ PASS  - " + display(context));
    }

    @Override
    public void testFailed(ExtensionContext context, Throwable cause) {
        System.out.println("❌ FAIL  - " + display(context) + " :: " + cause.getMessage());
    }

    @Override
    public void testAborted(ExtensionContext context, Throwable cause) {
        System.out.println("⚠️  ABORT - " + display(context) + (cause != null ? " :: " + cause.getMessage() : ""));
    }

    @Override
    public void testDisabled(ExtensionContext context, java.util.Optional<String> reason) {
        System.out.println("⏭️  SKIP  - " + display(context) + reason.map(r -> " :: " + r).orElse(""));
    }

    @Override
    public void beforeAll(ExtensionContext context) {
        // Optional: banner per class
        System.out.println("---- Running test class: " + context.getRequiredTestClass().getSimpleName() + " ----");
    }

    @Override
    public void afterAll(ExtensionContext context) {
        // Optional: footer per class
        System.out.println("---- Finished test class: " + context.getRequiredTestClass().getSimpleName() + " ----");
    }
}
