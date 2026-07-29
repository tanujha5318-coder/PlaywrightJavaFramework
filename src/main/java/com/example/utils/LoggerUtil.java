package com.example.utils;

import java.io.IOException;
import java.util.logging.FileHandler;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

public class LoggerUtil {
    private static final Logger logger;

    static {
        try {
            Logger root = Logger.getLogger("PlaywrightFramework");
            FileUtils.ensureDir("target/logs");
            FileHandler fh = new FileHandler("target/logs/test.log", true);
            fh.setFormatter(new SimpleFormatter());
            root.addHandler(fh);
            root.setLevel(Level.INFO);
            logger = root;
        } catch (IOException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    public static Logger getLogger() {
        return logger;
    }
}
