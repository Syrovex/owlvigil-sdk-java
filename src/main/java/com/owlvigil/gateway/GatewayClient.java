package com.owlvigil.gateway;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.owlvigil.core.ApiResponse;
import com.owlvigil.core.RequestOptions;
import com.owlvigil.internal.HttpTransport;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

public final class GatewayClient {
    private final HttpTransport transport;
    private final ObjectMapper mapper;

    public GatewayClient(HttpTransport transport, ObjectMapper mapper) {
        this.transport = Objects.requireNonNull(transport, "transport");
        this.mapper = Objects.requireNonNull(mapper, "mapper");
    }

    public ApiResponse<ModelList> listModels() {
        return listModels(RequestOptions.defaults());
    }

    public ApiResponse<ModelList> listModels(RequestOptions options) {
        return listModels(null, options);
    }

    public ApiResponse<ModelList> listModels(String include, RequestOptions options) {
        String path = include == null || include.trim().isEmpty()
                ? "/v1/models"
                : "/v1/models?include=" + encodeSegment(include);
        return transport.execute("GET", path, null, ModelList.class, options);
    }

    public ApiResponse<JsonNode> getModel(String model) {
        return getModel(model, null, RequestOptions.defaults());
    }

    public ApiResponse<JsonNode> getModel(String model, String include, RequestOptions options) {
        String base = "/v1/models/" + encodeSegment(requireNonBlank(model, "model"));
        String path = include == null || include.trim().isEmpty()
                ? base
                : base + "?include=" + encodeSegment(include);
        return transport.execute("GET", path, null, JsonNode.class, options);
    }

    public ApiResponse<JsonNode> listAnthropicModels() {
        return listAnthropicModels(RequestOptions.defaults());
    }

    public ApiResponse<JsonNode> listAnthropicModels(RequestOptions options) {
        return transport.execute("GET", "/anthropic/v1/models", null, JsonNode.class, options);
    }

    public ApiResponse<ChatCompletion> createChatCompletion(ChatCompletionRequest request) {
        return createChatCompletion(request, RequestOptions.defaults());
    }

    public ApiResponse<ChatCompletion> createChatCompletion(ChatCompletionRequest request, RequestOptions options) {
        return transport.execute("POST", "/v1/chat/completions", Objects.requireNonNull(request, "request"), ChatCompletion.class, options);
    }

    public ApiResponse<JsonNode> createChatCompletion(JsonNode request, RequestOptions options) {
        return transport.execute("POST", "/v1/chat/completions", Objects.requireNonNull(request, "request"), JsonNode.class, options);
    }

    public SseStream createChatCompletionStream(ChatCompletionRequest request) {
        return createChatCompletionStream(request, RequestOptions.defaults());
    }

    public SseStream createChatCompletionStream(ChatCompletionRequest request, RequestOptions options) {
        return new SseStream(transport.openStream("/v1/chat/completions", Objects.requireNonNull(request, "request").streaming(), options));
    }

    public SseStream createChatCompletionStream(JsonNode request, RequestOptions options) {
        return openJsonStream("/v1/chat/completions", request, options);
    }

    public ApiResponse<JsonNode> createResponse(String model, JsonNode input) {
        return createResponse(model, input, RequestOptions.defaults());
    }

    public ApiResponse<JsonNode> createResponse(String model, JsonNode input, RequestOptions options) {
        ObjectNode body = mapper.createObjectNode().put("model", requireNonBlank(model, "model"));
        body.set("input", Objects.requireNonNull(input, "input"));
        return transport.execute("POST", "/v1/responses", body, JsonNode.class, options);
    }

    public SseStream createResponseStream(String model, JsonNode input) {
        return createResponseStream(model, input, RequestOptions.defaults());
    }

    public SseStream createResponseStream(String model, JsonNode input, RequestOptions options) {
        ObjectNode body = mapper.createObjectNode().put("model", requireNonBlank(model, "model")).put("stream", true);
        body.set("input", Objects.requireNonNull(input, "input"));
        return new SseStream(transport.openStream("/v1/responses", body, options));
    }

    public ApiResponse<JsonNode> getResponse(String responseId) {
        return getResponse(responseId, RequestOptions.defaults());
    }

    public ApiResponse<JsonNode> getResponse(String responseId, RequestOptions options) {
        return transport.execute("GET", "/v1/responses/" + encodeSegment(requireNonBlank(responseId, "responseId")), null, JsonNode.class, options);
    }

    public ApiResponse<JsonNode> cancelResponse(String responseId) {
        return cancelResponse(responseId, RequestOptions.defaults());
    }

    public ApiResponse<JsonNode> cancelResponse(String responseId, RequestOptions options) {
        return transport.execute("POST", "/v1/responses/" + encodeSegment(requireNonBlank(responseId, "responseId")) + "/cancel", null, JsonNode.class, options);
    }

    public ApiResponse<JsonNode> deleteResponse(String responseId) {
        return deleteResponse(responseId, RequestOptions.defaults());
    }

    public ApiResponse<JsonNode> deleteResponse(String responseId, RequestOptions options) {
        return transport.execute("DELETE", "/v1/responses/" + encodeSegment(requireNonBlank(responseId, "responseId")), null, JsonNode.class, options);
    }

    public ApiResponse<JsonNode> createEmbeddings(String model, JsonNode input) {
        return createEmbeddings(model, input, RequestOptions.defaults());
    }

    public ApiResponse<JsonNode> createEmbeddings(String model, JsonNode input, RequestOptions options) {
        ObjectNode body = mapper.createObjectNode().put("model", requireNonBlank(model, "model"));
        body.set("input", Objects.requireNonNull(input, "input"));
        return transport.execute("POST", "/v1/embeddings", body, JsonNode.class, options);
    }

    public ApiResponse<JsonNode> createAnthropicMessage(JsonNode request) {
        return createAnthropicMessage(request, RequestOptions.defaults());
    }

    public ApiResponse<JsonNode> createAnthropicMessage(JsonNode request, RequestOptions options) {
        return transport.execute("POST", "/v1/messages", Objects.requireNonNull(request, "request"), JsonNode.class, options);
    }

    public SseStream createAnthropicMessageStream(JsonNode request) {
        return createAnthropicMessageStream(request, RequestOptions.defaults());
    }

    public SseStream createAnthropicMessageStream(JsonNode request, RequestOptions options) {
        return openJsonStream("/v1/messages", request, options);
    }

    private SseStream openJsonStream(String path, JsonNode request, RequestOptions options) {
        Objects.requireNonNull(request, "request");
        if (!request.isObject()) throw new IllegalArgumentException("request must be a JSON object");
        ObjectNode body = (ObjectNode) request.deepCopy();
        body.put("stream", true);
        return new SseStream(transport.openStream(path, body, options));
    }

    private static String requireNonBlank(String value, String name) {
        if (value == null || value.trim().isEmpty()) throw new IllegalArgumentException(name + " is required");
        return value;
    }

    private static String encodeSegment(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8).replace("+", "%20");
    }
}
