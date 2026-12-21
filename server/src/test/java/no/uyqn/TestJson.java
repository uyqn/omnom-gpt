package no.uyqn;

import java.util.HashMap;
import java.util.Map;

public class TestJson {

    private final Map<String, Object> map;

    private TestJson() {
        this.map = new HashMap<>();
    }

    public TestJson set(String key, Object value) {
        this.map.put(key, value);
        return this;
    }

    public Map<String, Object> build() {
        return this.map;
    }

    public static TestJson builder() {
        return new TestJson();
    }
}
