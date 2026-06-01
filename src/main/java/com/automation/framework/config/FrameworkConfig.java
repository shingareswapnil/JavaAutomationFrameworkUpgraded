package com.automation.framework.config;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

/**
 * Central framework configuration loaded from config/framework-config.yaml.
 * Values can be overridden via system properties (e.g. -Dbrowser=firefox).
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class FrameworkConfig {

    private String browser       = "chrome";
    private boolean headless     = false;

    // Override from system property if present
    public String getBrowser() {
        return System.getProperty("browser", browser);
    }

    public boolean isHeadless() {
        String prop = System.getProperty("headless");
        return prop != null ? Boolean.parseBoolean(prop) : headless;
    }

	public int getExplicitWait() {
		return 0;
	}

	public boolean isRemoteExecution() {
		return false;
	}

	public long getImplicitWait() {
		// TODO Auto-generated method stub
		return 0;
	}

	public long getPageLoadTimeout() {
		// TODO Auto-generated method stub
		return 0;
	}

	public String getGridUrl() {
		// TODO Auto-generated method stub
		return null;
	}
}
