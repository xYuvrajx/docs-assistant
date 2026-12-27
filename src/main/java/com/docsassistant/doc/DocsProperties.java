package com.docsassistant.doc;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;
import java.util.Map;

// from application.yaml: project name -> what it is, and project name -> its files
@ConfigurationProperties("docs")
public record DocsProperties(Map<String, String> about, Map<String, List<String>> projects) {
}
