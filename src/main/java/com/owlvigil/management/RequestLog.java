package com.owlvigil.management;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;

@JsonIgnoreProperties(ignoreUnknown = true)
public final class RequestLog {
    @JsonProperty("request_id") public String requestId;
    public String model;
    public String status;
    @JsonProperty("status_code") public int statusCode;
    @JsonProperty("latency_ms") public Long latencyMs;
    @JsonProperty("ttft_ms") public Long ttftMs;
    @JsonProperty("gateway_overhead_ms") public Long gatewayOverheadMs;
    @JsonProperty("upstream_latency_ms") public Long upstreamLatencyMs;
    @JsonProperty("tokens_per_second") public Double tokensPerSecond;
    @JsonProperty("total_tokens") public long totalTokens;
    @JsonProperty("total_cost") public BigDecimal totalCost;
    public String requestId() { return requestId; }
    public String model() { return model; }
    public String status() { return status; }
    public int statusCode() { return statusCode; }
    public Long latencyMs() { return latencyMs; }
    public Long ttftMs() { return ttftMs; }
    public Long gatewayOverheadMs() { return gatewayOverheadMs; }
    public Long upstreamLatencyMs() { return upstreamLatencyMs; }
    public Double tokensPerSecond() { return tokensPerSecond; }
    public long totalTokens() { return totalTokens; }
    public BigDecimal totalCost() { return totalCost; }
}
