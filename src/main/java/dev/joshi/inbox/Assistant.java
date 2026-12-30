package dev.joshi.inbox;

import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.security.*;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class Assistant {
    private final EmbeddingModel embeddings;
    private final JdbcTemplate db;
    private final Writer writer;
    public Assistant(EmbeddingModel embeddings,JdbcTemplate db,Writer writer){
        this.embeddings=embeddings;this.db=db;this.writer=writer;
    }
    private String vector(String text){return Arrays.toString(embeddings.embed(text));}

    @Async
    public CompletableFuture<String> process(String account,String text,boolean remember) throws NoSuchAlgorithmException {
        String query=vector(text);
        if(remember){
            db.update("INSERT INTO memories(account,content,embedding) VALUES(?,?,?::vector) ON CONFLICT DO NOTHING",
                account,text,query);
            return CompletableFuture.completedFuture("Saved to private context.");
        }
        List<String> notes=db.queryForList("""
            SELECT content FROM memories WHERE account=? AND (embedding <=> ?::vector)<0.55
            ORDER BY embedding <=> ?::vector LIMIT 3
            """,String.class,account,query,query);
        String history=String.join("\n---\n",notes);
        String key=HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
            .digest((account+"\0"+history+"\0"+text).getBytes(StandardCharsets.UTF_8)));
        return CompletableFuture.completedFuture(writer.write(key,history,text));
    }
}
