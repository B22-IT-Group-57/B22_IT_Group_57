package lk.uom.qa.api.common;

import com.fasterxml.jackson.databind.JsonNode;

public record ApiResult(int status, JsonNode body) {
    public String message(){
        return body.path("message").asText();
    }

    public boolean success(){
        return body.path("success").asBoolean();
    }

    public JsonNode data(){
        return body.path("data");
    }

    public String error(String field){
        return body.path("errors").path(field).asText();
    }
}
