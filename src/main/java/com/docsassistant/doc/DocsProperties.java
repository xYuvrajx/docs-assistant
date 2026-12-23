package com.docsassistant.doc;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;
import java.util.Map;

// the docs list from application.yaml: project name -> its files
@ConfigurationProperties("docs")
public record DocsProperties(Map<String, List<String>> projects) {
}
