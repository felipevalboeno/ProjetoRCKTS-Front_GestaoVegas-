package br.com.felipevalboeno.front_gestao_vagas.modules.candidate.service;


import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import br.com.felipevalboeno.front_gestao_vagas.modules.candidate.dto.Token;

@Service
public class CandidateService {
    
    public Token login(String username, String password){
        RestTemplate rt = new RestTemplate();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);


        Map<String, String> data = new HashMap<>();

        data.put("username", username);
        data.put("password", password);

        HttpEntity<Map<String, String>> request = new HttpEntity<>(data, headers);

        var result = rt.postForObject("http://3.139.102.156:8080/candidate/auth",request, Token.class);

        System.out.println("RETORNO DAS REQUISIÇÃO");
        
        System.out.println("########################");
        System.out.println(result);
        return result;
    }
}
