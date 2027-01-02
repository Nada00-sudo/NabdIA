package com.nabdia.users;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import com.fasterxml.jackson.databind.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties={
    "spring.datasource.url=${TEST_DB_URL:jdbc:h2:mem:test;MODE=PostgreSQL}",
    "JWT_SECRET=AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA="})
@AutoConfigureMockMvc
class ApiTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @org.springframework.test.context.bean.override.mockito.MockitoBean
    com.nabdia.users.service.GuidanceClient guidance;
    static final String ROOT="/api/sessions";
    static final String USER="{\"email\":\"test@example.org\",\"password\":\"test-only123\"}";

    JsonNode call(String path, String token, String body, int expected) throws Exception {
        var req = body==null ? get(path) : post(path).contentType("application/json").content(body);
        if(token!=null) req.header("Authorization","Bearer "+token);
        var result = mvc.perform(req).andExpect(status().is(expected)).andReturn();
        return json.readTree(result.getResponse().getContentAsByteArray());
    }

    @Test void accountJourney() throws Exception {
        assertEquals("UP",call("/health",null,null,200).get("status").asText());
        assertEquals("USER",call("/api/auth/register",null,USER,201).get("role").asText());
        call("/api/auth/register",null,USER,409);
        call("/api/auth/login",null,USER.replace("123","456"),401);
        String token = call("/api/auth/login",null,USER,200).get("token").asText();
        String id = call(ROOT,token,"{\"latitude\":35.7,\"longitude\":-5.8}",201).get("id").asText();
        String path = ROOT+"/"+id;
        String other = call("/api/auth/register",null,USER.replace("test@","other@"),201).get("token").asText();
        call(path+"/bilan",other,null,404);
        assertTrue(call(ROOT+"/history",other,null,200).isEmpty());
        String answer="{\"question\":\"Test ?\",\"answer\":false}";
        call(path+"/responses",other,answer,404);
        call(path+"/responses",token,answer,201);
        String retry=answer.replace("}",",\"operationId\":\"mobile-1\"}");
        call(path+"/responses",token,retry,201);
        call(path+"/responses",token,retry,201);
        call(path+"/responses",token,retry.replace("false","true"),409);
        assertEquals(2,call(path+"/bilan",token,null,200).get("responses").size());
        call(path+"/close",token,"{\"scenario\":\"AVC\"}",200);
        call(path+"/responses",token,answer,409);
        var report=call(path+"/bilan",token,null,200);
        assertEquals("AVC",report.at("/session/scenario").asText());
        assertEquals("false",report.at("/responses/0/answer").asText());
        assertEquals(id,call(ROOT+"/history",token,null,200).at("/0/id").asText());
    }

    @Test void guestIsolation() throws Exception {
        var guest=call(ROOT,null,"{}",201);
        String path=ROOT+"/"+guest.get("id").asText();
        String token=guest.at("/guest/token").asText();
        call(path+"/bilan",null,null,401);
        call(path+"/bilan",token,null,200);
        call(path+"/bilan",call(ROOT,null,"{}",201).at("/guest/token").asText(),null,404);
        call(ROOT+"/history",token,null,403);
        call(path+"/responses",token,"{\"question\":\"Test\"}",400);
    }

    @Test void authenticatedGuidanceAndReplay() throws Exception {
        var guest = call(ROOT,null,"{}",201);
        String id=guest.get("id").asText(), path=ROOT+"/"+id, token=guest.at("/guest/token").asText();
        String other=call(ROOT,null,"{}",201).at("/guest/token").asText();
        var first=json.createObjectNode().put("session_id",id).put("scenario","HEMORRAGIE")
            .put("current_step",1).put("question","Question fictive ?").put("instruction","Exercice")
            .put("finished",false).put("protocol_id",1).put("protocol_version",1).put("protocol_status","TEST");
        var end=json.createObjectNode().put("session_id",id).put("scenario","HEMORRAGIE")
            .put("current_step",2).put("finished",true).put("instruction","Fin fictive")
            .put("protocol_id",1).put("protocol_version",1).put("protocol_status","TEST");
        org.mockito.Mockito.when(guidance.start(id,"Exercice")).thenReturn(first);
        org.mockito.Mockito.when(guidance.next(id,1,"op-1",true)).thenReturn(end);
        call(path+"/guidance",other,"{\"message\":\"Exercice\"}",404);
        call(path+"/guidance",token,"{\"message\":\"Exercice\"}",200);
        call(path+"/guidance",token,"{\"message\":\"Exercice\"}",200);
        String next="{\"currentStep\":1,\"operationId\":\"op-1\",\"answer\":true}";
        call(path+"/guidance/next",token,next,200);
        call(path+"/guidance/next",token,next,200);
        call(path+"/guidance/next",token,next.replace("true","false"),409);
        org.mockito.Mockito.verify(guidance,org.mockito.Mockito.times(1)).start(id,"Exercice");
        org.mockito.Mockito.verify(guidance,org.mockito.Mockito.times(1)).next(id,1,"op-1",true);
        call(path+"/location",token,"{\"latitude\":35.7,\"longitude\":-5.8}",200);
        call(path+"/close",token,"{\"scenario\":\"INCONNU\"}",200);
        var report=call(path+"/bilan",token,null,200);
        assertEquals(1,report.get("responses").size());
        assertEquals("HEMORRAGIE",report.at("/session/scenario").asText());
        assertEquals(35.7,report.at("/session/latitude").asDouble());
    }

    @Test void invalidInput() throws Exception {
        call(ROOT,"invalid","{}",401);
        call(ROOT,null,"{\"latitude\":91,\"longitude\":0}",400);
        call(ROOT,null,"{\"latitude\":0}",400);
        call("/api/auth/register",null,USER.replace("}",",\"role\":\"ADMIN\"}"),400);
    }
}
