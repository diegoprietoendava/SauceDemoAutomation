package com.project.intern.data;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.project.intern.data.dto.OrderFlowData;

import java.io.InputStream;

public class TestDataFacade {

    private final ObjectMapper mapper;

    public TestDataFacade() {
        this.mapper = new ObjectMapper()
                .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    }

    public TestDataFacade(ObjectMapper customMapper) {
        this.mapper = customMapper;
    }

    // Load the flow
    public OrderFlowData getOrderFlow() {
        return readJson("/data/order_flow.json");
    }

    // Allows to load another flow.
    public OrderFlowData getOrderFlow(String resourcePath) {
        if (resourcePath == null || resourcePath.isBlank()) {
            throw new IllegalArgumentException("resourcePath can't be null/blank");
        }
        if (!resourcePath.endsWith(".json")) {
            throw new IllegalArgumentException("Only JSON. Resource: " + resourcePath);
        }
        return readJson(resourcePath.startsWith("/") ? resourcePath : ("/" + resourcePath));
    }

    private OrderFlowData readJson(String resourcePath) {
        try (InputStream is = getResource(resourcePath)) {
            if (is == null) {
                throw new IllegalStateException("Classpath not found: " + resourcePath);
            }
            OrderFlowData data = mapper.readValue(is, OrderFlowData.class);


            if (data.baseUrl == null || data.baseUrl.isBlank()) {
                throw new IllegalStateException("baseUrl is required in " + resourcePath);
            }
            if (data.user == null || data.user.username == null || data.user.password == null) {
                throw new IllegalStateException("user.username y user.password are required in " + resourcePath);
            }
            if (data.items == null || data.items.isEmpty()) {
                throw new IllegalStateException("items can't be empy " + resourcePath);
            }
            return data;
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("Error while parsing JSON: " + resourcePath, e);
        }
    }

    private InputStream getResource(String resourcePath) {
        return Thread.currentThread().getContextClassLoader()
                .getResourceAsStream(resourcePath.startsWith("/") ? resourcePath.substring(1) : resourcePath);
    }
}
