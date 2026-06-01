package com.automation.framework.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Loads framework and environment configuration.
 * Priority (highest → lowest):
 *   1. System properties / CLI flags  (-Dbrowser=firefox)
 *   2. Environment-specific config    (config/staging.properties)
 *   3. Framework YAML defaults        (config/framework-config.yaml)
 */
public class ConfigLoader {

    private static final Logger log = LogManager.getLogger(ConfigLoader.class);
    private static ConfigLoader instance;

    private final FrameworkConfig frameworkConfig;
    private final Properties envProperties;

    private ConfigLoader() {
        frameworkConfig = loadFrameworkConfig();
        envProperties   = loadEnvProperties();
    }

    public static synchronized ConfigLoader getInstance() {
        if (instance == null) {
            instance = new ConfigLoader();
        }
        return instance;
    }

    public FrameworkConfig getFrameworkConfig() {
        return frameworkConfig;
    }

    /** Retrieve an env property; returns empty string if key not found. */
    public String get(String key) {
        // System property takes highest priority
        String sysProp = System.getProperty(key);
        if (sysProp != null && !sysProp.isBlank()) return sysProp;
        return envProperties.getProperty(key, "");
    }

    // ─── Private helpers ────────────────────────────────────────────────────

    private FrameworkConfig loadFrameworkConfig() {
        try (InputStream is = getClass().getClassLoader()
                .getResourceAsStream("config/framework-config.yaml")) {
            if (is == null) {
                log.warn("framework-config.yaml not found, using defaults.");
                return new FrameworkConfig();
            }
            ObjectMapper mapper = new ObjectMapper(new YAMLFactory());
            return mapper.readValue(is, FrameworkConfig.class);
        } catch (IOException e) {
            log.error("Failed to load framework-config.yaml", e);
            return new FrameworkConfig();
        }
    }

    private Properties loadEnvProperties() {
        String env = System.getProperty("env", "qa");
        String file = "config/" + env + ".properties";
        Properties props = new Properties();
        try (InputStream is = getClass().getClassLoader().getResourceAsStream(file)) {
            if (is != null) {
                props.load(is);
                log.info("Loaded env config: {}", file);
            } else {
                log.warn("Env config not found: {}", file);
            }
        } catch (IOException e) {
            log.error("Error loading env config: {}", file, e);
        }
        return props;
    }
}
