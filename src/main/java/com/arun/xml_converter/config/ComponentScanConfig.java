package com.arun.xml_converter.config;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration for component scanning
 * Ensures all Spring components are properly discovered
 */
@Configuration
@ComponentScan(basePackages = {
    "com.arun.xml_converter.service",
    "com.arun.xml_converter.controller", 
    "com.arun.xml_converter.ui",
    "com.arun.xml_converter.config"
})
public class ComponentScanConfig {
}
