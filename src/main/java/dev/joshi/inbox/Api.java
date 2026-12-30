package dev.joshi.inbox;

import java.security.Principal;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class Api {
    private final Assistant assistant;
    private final JdbcTemplate db;
    public Api(Assistant assistant,JdbcTemplate db){this.assistant=assistant;this.db=db;}
    record Input(String text,boolean remember){}
    @GetMapping("/api/token")
    public Map<String,String> csrf(CsrfToken token){return Map.of("token",token.getToken(),"header",token.getHeaderName());}
    @PostMapping("/api/process")
    public CompletableFuture<String> process(@RequestBody Input input,Principal user) throws Exception {
        try{return assistant.process(user.getName(),Privacy.clean(input.text()),input.remember());}
        catch(IllegalArgumentException ex){throw new ResponseStatusException(HttpStatus.BAD_REQUEST);}
    }
    @DeleteMapping("/api/notes")
    public String clear(Principal user){
        db.update("DELETE FROM memories WHERE account=?",user.getName());
        return "Notes removed. Cached responses expire within 10 minutes.";
    }
}
