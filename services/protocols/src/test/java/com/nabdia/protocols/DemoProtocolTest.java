package com.nabdia.protocols;
import com.nabdia.protocols.service.FicheService;
import com.nabdia.protocols.entity.StatutFiche;
import com.nabdia.protocols.exception.BusinessException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties={"spring.datasource.url=jdbc:h2:mem:demoprotocols;MODE=PostgreSQL",
    "spring.jpa.hibernate.ddl-auto=create-drop", "NABDIA_DEMO_MODE=true"})
class DemoProtocolTest {
    @Autowired FicheService service;
    @Test void sixFictionalFichesAndNoPromotion() {
        assertEquals(6,service.list().size());
        var fiche=service.search("HEMORRAGIE","fr");
        assertEquals(StatutFiche.TEST,fiche.statut());
        assertThrows(BusinessException.class,()->service.validate(fiche.id()));
    }
}
