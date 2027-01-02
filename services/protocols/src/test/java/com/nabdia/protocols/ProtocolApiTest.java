package com.nabdia.protocols;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties={
    "spring.datasource.url=jdbc:h2:mem:protocolapi;MODE=PostgreSQL",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "NABDIA_PROTOCOL_ADMIN_KEY=test-admin-key",
    "NABDIA_DEMO_MODE=false"
})
@AutoConfigureMockMvc
class ProtocolApiTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    static final String ROOT="/api/protocols";
    static final String KEY="X-Protocol-Admin-Key";
    static final String FIXTURE="""
        {"scenario":"HEMORRAGIE","langue":"fr","source":"Source fictive de test",
         "etapes":[{"ordre":1,"consigne":"Exercice","question":"Question fictive ?","typeQuestion":"OUI_NON",
         "transitions":[{"condition":"OUI","etapeSuivanteOrdre":2},{"condition":"NON","etapeSuivanteOrdre":3}]},
         {"ordre":2,"consigne":"Fin A","typeQuestion":"FIN","transitions":[]},
         {"ordre":3,"consigne":"Fin B","typeQuestion":"FIN","transitions":[]}]}
        """;

    @Test void validatedContract() throws Exception {
        mvc.perform(post(ROOT).contentType("application/json").content(FIXTURE)).andExpect(status().isForbidden());
        var response = mvc.perform(post(ROOT).header(KEY,"test-admin-key").contentType("application/json").content(FIXTURE))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.statut").value("DRAFT")).andReturn();
        long id=json.readTree(response.getResponse().getContentAsByteArray()).path("id").asLong();
        mvc.perform(get(ROOT+"/search?scenario=HEMORRAGIE&lang=fr")).andExpect(status().isNotFound());
        mvc.perform(put(ROOT+"/"+id).header(KEY,"test-admin-key").contentType("application/json")
                .content(FIXTURE.replace("Exercice","Exercice modifié"))).andExpect(status().isOk());
        mvc.perform(post(ROOT+"/"+id+"/submit").header(KEY,"test-admin-key")).andExpect(status().isOk());
        mvc.perform(post(ROOT+"/"+id+"/validate")).andExpect(status().isForbidden());
        mvc.perform(post(ROOT+"/"+id+"/validate").header(KEY,"test-admin-key")).andExpect(status().isOk());
        mvc.perform(get(ROOT+"/search?scenario=HEMORRAGIE&lang=fr")).andExpect(status().isOk())
                .andExpect(jsonPath("$.statut").value("VALIDATED"))
                .andExpect(jsonPath("$.etapes[0].question").value("Question fictive ?"))
                .andExpect(jsonPath("$.etapes[0].transitions[0].etapeSuivanteOrdre").value(2));
        mvc.perform(put(ROOT+"/"+id).header(KEY,"test-admin-key").contentType("application/json").content(FIXTURE))
                .andExpect(status().isConflict());
    }

    @Test void invalidTransition() throws Exception {
        mvc.perform(post(ROOT).header(KEY,"test-admin-key").contentType("application/json")
            .content(FIXTURE.replace("\"etapeSuivanteOrdre\":2","\"etapeSuivanteOrdre\":99")))
            .andExpect(status().isConflict());
    }
}
