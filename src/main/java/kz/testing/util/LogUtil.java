package kz.testing.util;

import java.io.IOException;
import java.util.logging.*;

/** Файлға және консольге әрекеттерді жазатын логгер. */
public final class LogUtil {
    private static final Logger LOGGER = Logger.getLogger("KnowledgeTestingSystem");

    static {
        try {
            LOGGER.setUseParentHandlers(true);
            FileHandler handler = new FileHandler("app.log", true);
            handler.setFormatter(new SimpleFormatter());
            LOGGER.addHandler(handler);
        } catch (IOException e) {
            LOGGER.warning("Лог файлын ашу мүмкін емес: " + e.getMessage());
        }
    }

    private LogUtil() {}

    public static Logger getLogger() { return LOGGER; }
}
