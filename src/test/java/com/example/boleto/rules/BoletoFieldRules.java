package com.example.boleto.rules;
import org.json.JSONObject;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
public class BoletoFieldRules {
    public static class FieldRule {
        public String type;
        public Integer minLength;
        public Integer maxLength;
        public Double minimum;
        public String pattern;
        public boolean required;
    }
    public static Map<String, FieldRule> loadFromResource(String resourcePath) throws Exception {
        InputStream is = BoletoFieldRules.class.getClassLoader().getResourceAsStream(resourcePath);
        if (is == null) throw new RuntimeException("Rules file not found: " + resourcePath);
        String txt = new String(is.readAllBytes(), StandardCharsets.UTF_8);
        JSONObject json = new JSONObject(txt);
        Map<String, FieldRule> map = new HashMap<>();
        Iterator<String> keys = json.keys();
        while (keys.hasNext()) {
            String key = keys.next();
            JSONObject o = json.getJSONObject(key);
            FieldRule fr = new FieldRule();
            fr.type = o.optString("type", null);
            fr.minLength = o.has("minLength") ? o.getInt("minLength") : null;
            fr.maxLength = o.has("maxLength") ? o.getInt("maxLength") : null;
            fr.minimum = o.has("minimum") ? o.getDouble("minimum") : null;
            fr.pattern = o.has("pattern") ? o.getString("pattern") : null;
            fr.required = o.optBoolean("required", false);
            map.put(key, fr);
        }
        return map;
    }
}
