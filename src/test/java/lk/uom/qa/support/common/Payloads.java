package lk.uom.qa.support.common;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.io.IOException;
import java.io.InputStream;

public final class Payloads {
    private static final ObjectMapper MAPPER = new ObjectMapper();

    private Payloads() { }

    /** load("plant/plant.json") reads src/test/resources/payloads/plant/plant.json */
    public static ObjectNode load(String name) {
        try (InputStream in = Payloads.class.getClassLoader()
                .getResourceAsStream("payloads/" + name)) {
            if (in == null) {
                throw new IllegalStateException("Payload not found: payloads/" + name);
            }
            return (ObjectNode) MAPPER.readTree(in);
        } catch (IOException e) {
            throw new IllegalStateException("Could not read payloads/" + name, e);
        }
    }
}
