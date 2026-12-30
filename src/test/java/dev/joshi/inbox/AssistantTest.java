package dev.joshi.inbox;

import org.junit.jupiter.api.Test;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.jdbc.core.JdbcTemplate;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

class AssistantTest {
    @Test void rememberingDoesNotDraft() throws Exception {
        var embeddings=mock(EmbeddingModel.class);
        var db=mock(JdbcTemplate.class);
        var writer=mock(Writer.class);
        when(embeddings.embed("demo")).thenReturn(new float[]{1f,2f});
        var assistant=new Assistant(embeddings,db,writer);
        assertEquals("Saved to private context.",assistant.process("owner","demo",true).join());
        verify(db).update(startsWith("INSERT INTO memories"),eq("owner"),eq("demo"),eq("[1.0, 2.0]"));
        verifyNoInteractions(writer);
    }
}
