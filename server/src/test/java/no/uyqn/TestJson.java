package no.uyqn;

import java.util.HashMap;
import java.util.Map;

public class TestData {
    private final Map<String, Object> map;

    private TestData() {
        this.map = new HashMap<>();
    }

    public TestData put(String key, Object value) {
        this.map.put(key, value);
        return this;
    }

    public Map<String, Object> build() {
        return this.map;
    }

    public static TestData builder() {
        return new TestData();
    }
}
