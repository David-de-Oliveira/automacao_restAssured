
package com.example.boleto.utils;
import com.example.boleto.rules.BoletoFieldRules;
import com.example.boleto.rules.BoletoFieldRules.FieldRule;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.Map;
public class BoletoDataGenerator {
    public static JSONObject generateValid(Map<String, FieldRule> rules) {
        JSONObject obj = new JSONObject();
        rules.forEach((k,r)-> obj.put(k, generateValidValue(r)));
        return obj;
    }
    public static JSONArray generateInvalidGroups(Map<String, FieldRule> rules) {
        JSONArray groups = new JSONArray();
        JSONObject baseValid = generateValid(rules);
        rules.forEach((field, rule) -> {
            JSONArray variations = new JSONArray();
            if ("string".equals(rule.type)) {
                JSONObject v1 = new JSONObject();
                v1.put("type","Vazio");
                JSONObject body1 = new JSONObject(baseValid.toString());
                body1.put(field, "");
                v1.put("body", body1);
                variations.put(v1);
            }
            if (rule.minLength != null && "string".equals(rule.type) && rule.minLength > 0) {
                JSONObject v2 = new JSONObject();
                v2.put("type","Curto");
                JSONObject body2 = new JSONObject(baseValid.toString());
                int len = Math.max(0, rule.minLength - 1);
                body2.put(field, repeat('A', len));
                v2.put("body", body2);
                variations.put(v2);
            }
            if (rule.maxLength != null && "string".equals(rule.type)) {
                JSONObject v3 = new JSONObject();
                v3.put("type","Longo");
                JSONObject body3 = new JSONObject(baseValid.toString());
                body3.put(field, repeat('A', rule.maxLength + 5));
                v3.put("body", body3);
                variations.put(v3);
            }
            if (rule.pattern != null) {
                JSONObject v4 = new JSONObject();
                v4.put("type","FormatoInvalido");
                JSONObject body4 = new JSONObject(baseValid.toString());
                body4.put(field, "INVALID_FORMAT_@@@");
                v4.put("body", body4);
                variations.put(v4);
            }
            JSONObject v5 = new JSONObject();
            v5.put("type","Ausente");
            JSONObject body5 = new JSONObject(baseValid.toString());
            body5.remove(field);
            v5.put("body", body5);
            variations.put(v5);
            JSONObject group = new JSONObject();
            group.put("field", field);
            group.put("variations", variations);
            groups.put(group);
        });
        return groups;
    }
    private static String repeat(char c, int times) {
        if (times <= 0) return "";
        StringBuilder sb = new StringBuilder();
        for (int i=0;i<times;i++) sb.append(c);
        return sb.toString();
    }
    private static Object generateValidValue(FieldRule r) {
        if (r.type == null) return JSONObject.NULL;
        switch (r.type) {
            case "string":
                int len = (r.minLength != null ? r.minLength : 1) + Math.min(5, (r.maxLength!=null?Math.max(0,r.maxLength - (r.minLength!=null?r.minLength:1)):5));
                StringBuilder sb = new StringBuilder();
                for (int i=0;i<len;i++) sb.append('A');
                return sb.toString();
            case "number": case "decimal":
                return (r.minimum != null ? r.minimum + 1 : 1);
            default:
                return JSONObject.NULL;
        }
    }
}
