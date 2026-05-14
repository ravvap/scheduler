package com.smartcode.scheduler;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

@Component
public class SchedulerPropertiesConfiguration {

    private static final Logger logger = LoggerFactory.getLogger(SchedulerPropertiesConfiguration.class);

    @Autowired
    private Environment env;

    private static final String SMARTCODE_OFFSET_DEFAULT_ENV = "SMARTCODE_OFFSET_DEFAULT";
    private static final String SMARTCODE_OFFSET_DEFAULT_SYSPROP = "smartcode.offset.default";

    private static final String SMARTCODE_LIMIT_DEFAULT_ENV = "SMARTCODE_LIMIT_DEFAULT";
    private static final String SMARTCODE_LIMIT_DEFAULT_SYSPROP = "smartcode.limit.default";

    private static final String SMARTCODE_SORT_DIRECTION_DEFAULT_ENV = "SMARTCODE_SORT_DIRECTION_DEFAULT";
    private static final String SMARTCODE_SORT_DIRECTION_DEFAULT_SYSPROP = "smartcode.sort.direction.default";

    private static final String SMARTCODE_JOBS_DEFAULT_ENV = "SMARTCODE_JOBS_DEFAULT";
    private static final String SMARTCODE_JOBS_DEFAULT_SYSPROP = "smartcode.jobs.default";

    /**
     * @return the default offset for smartcode
     */
    public String getsmartcodeOffsetDefault() {
        return getConfigurationProperty(SMARTCODE_OFFSET_DEFAULT_ENV, SMARTCODE_OFFSET_DEFAULT_SYSPROP, "0");
    }

    /**
     * @return the default limit for smartcode
     */
    public String getsmartcodeLimitDefault() {
        return getConfigurationProperty(SMARTCODE_LIMIT_DEFAULT_ENV, SMARTCODE_LIMIT_DEFAULT_SYSPROP, "10");
    }

    /**
     * @return the default sort direction for smartcode
     */
    public String getsmartcodeSortDirectionDefault() {
        return getConfigurationProperty(SMARTCODE_SORT_DIRECTION_DEFAULT_ENV, SMARTCODE_SORT_DIRECTION_DEFAULT_SYSPROP, "ASC");
    }


    /**
     * @return the default job package for smartcode
     */
    public String getsmartcodeJobsDefault() {
        return getConfigurationProperty(SMARTCODE_JOBS_DEFAULT_ENV, SMARTCODE_JOBS_DEFAULT_SYSPROP, "com.smartcode.scheduler.samplejobs");
    }




    /**
     * Looks for the given key in the following places (in order):
     *
     * 1) Environment variables
     * 2) System Properties
     *
     * @param envKey
     * @param sysPropKey
     * @param defaultValue
     * @return the configured property value or default value if not found
     */
    private String getConfigurationProperty(String envKey, String sysPropKey, String defaultValue) {
        String value = env.getProperty(sysPropKey);
        if (value == null || value.trim().isEmpty()) {
            value = System.getenv(envKey);
        }
        if (value == null || value.trim().isEmpty()) {
            value = defaultValue;
        }
        logger.debug("Config Property: {}/{} = {}", envKey, sysPropKey, value);
        return value;
    }
}