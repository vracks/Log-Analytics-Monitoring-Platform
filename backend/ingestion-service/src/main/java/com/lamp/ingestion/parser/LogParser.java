package com.lamp.ingestion.parser;

import com.lamp.ingestion.dto.LogIngestionRequest;

import java.util.Optional;

public interface LogParser {

    Optional<LogIngestionRequest> parse(String rawLog);

    boolean canParse(String rawLog);

    String getFormat();
}
