package test.java.com.exemple.boleto.steps;
import com.example.boleto.rules.BoletoFieldRules;
import com.example.boleto.rules.BoletoFieldRules.FieldRule;
import com.example.boleto.services.ApiService;
import com.example.boleto.utils.BoletoDataGenerator;
import io.cucumber.java.en.*;
import io.restassured.response.Response;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.Map;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
public class BoletoSteps {
    private String endpoint;
    private Response lastResponse;
    private Map<String, FieldRule> rules;
    @Given("que eu tenho o endpoint {string}")
    public void setEndpoint(String ep){ this.endpoint = ep; }
    @Given("que carreguei as regras de boleto de {string}")
    public void loadRules(String resource) throws Exception { rules = BoletoFieldRules.loadFromResource(resource); }
    @When("eu gero dados validos e envio")
    public void generateAndSendValid(){
        JSONObject body = BoletoDataGenerator.generateValid(rules);
        lastResponse = ApiService.post(endpoint, body);
        System.out.println("ENVIADO VALIDO: " + body.toString());
        System.out.println("STATUS: " + lastResponse.getStatusCode());
    }
    @Then("o retorno deve ser {int}")
    public void validateStatus(int expected){ assertThat(lastResponse.getStatusCode(), is(expected)); }
    @When("eu gero e envio casos invalidos por campo")
    public void generateAndSendInvalidPerField(){
        JSONArray groups = BoletoDataGenerator.generateInvalidGroups(rules);
        for (int i=0;i<groups.length();i++){
            JSONObject g = groups.getJSONObject(i);
            String field = g.getString("field");
            JSONArray vars = g.getJSONArray("variations");
            for (int j=0;j<vars.length();j++) {
                JSONObject v = vars.getJSONObject(j);
                String type = v.getString("type");
                JSONObject body = v.getJSONObject("body");
                Response r = ApiService.post(endpoint, body);
                System.out.println("ENVIO INVALIDO (campo="+field+", tipo="+type+"): " + body.toString());
                System.out.println("STATUS: " + r.getStatusCode());
                lastResponse = r;
            }
        }
    }
}
