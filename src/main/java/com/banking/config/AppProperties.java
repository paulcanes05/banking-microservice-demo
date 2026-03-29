package com.banking.config;

import java.util.HashMap;
import java.util.Map;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app")
public class AppProperties {

    /**
     * Map of demo username -> password (plain text for demo only).
     */
    private Map<String, String> demoUsers = new HashMap<>();

    public Map<String, String> getDemoUsers() {
        return demoUsers;
    }

    public void setDemoUsers(Map<String, String> demoUsers) {
        this.demoUsers = demoUsers;
    }
}
