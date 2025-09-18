package com.omnibus.config;

import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.TestWatcher;

import lombok.extern.slf4j.Slf4j;

@Slf4j

public class ResultWatcher implements TestWatcher{

    /**
	 * Invoked after a test has completed successfully.
	 *
	 * <p>The default implementation does nothing. Concrete implementations can
	 * override this method as appropriate.
	 *
	 * @param context the current extension context; never {@code null}
	 */
    @Override
	public void testSuccessful(ExtensionContext context) {
		log.info("✅ success: " + context.getDisplayName());
	}

	/**
	 * Invoked after a test has failed.
	 *
	 * <p>The default implementation does nothing. Concrete implementations can
	 * override this method as appropriate.
	 *
	 * @param context the current extension context; never {@code null}
	 * @param cause the throwable that caused test failure; may be {@code null}
	 */
    @Override
	public void testFailed(ExtensionContext context, Throwable cause) {
        log.info("❌ failed: ".concat(context.getDisplayName()).concat(cause.getClass().getSimpleName()));
	}
}
