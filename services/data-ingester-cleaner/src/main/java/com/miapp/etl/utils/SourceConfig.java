package com.miapp.etl.utils;

import java.util.regex.Pattern;

public class SourceConfig {
    private final String domainQuery;
    private final Pattern includePattern;
    private final Pattern excludePattern;

    public SourceConfig(String domainQuery, String includeRegex, String excludeRegex) {
        this.domainQuery = domainQuery;
        // El includeRegex asegura que sea un artículo y no una sección
        this.includePattern = Pattern.compile(includeRegex);
        // El excludeRegex para cosas como ?outputType=amp
        this.excludePattern = excludeRegex != null ? Pattern.compile(excludeRegex) : null;
    }

    public boolean isValid(String url) {
        boolean matchesInclude = includePattern.matcher(url).matches();
        boolean matchesExclude = (excludePattern != null && excludePattern.matcher(url).find());
        return matchesInclude && !matchesExclude;
    }

    public String getDomainQuery() { return domainQuery; }
}