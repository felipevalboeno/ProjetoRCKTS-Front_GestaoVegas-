package br.com.felipevalboeno.front_gestao_vagas.modules.candidate.service;


import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;



@Service
public class ApplyJobService {

    @Value("${host.api.gestao.vagas}")
    private String hostApiGestaoVagas;

    public String execute(String token, String  idJob) {
        
        RestTemplate rt = new RestTemplate();
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);      
        headers.setBearerAuth(token);
       
        
        //HttpEntity<UUID> request = new HttpEntity<>(UUID.fromString(idJob), headers);

       HttpEntity<UUID> request = new HttpEntity<>(UUID.fromString(idJob), headers);

       var url = hostApiGestaoVagas.concat("/candidate/job/apply");
        var result = rt.postForObject(url, request, String.class);

        System.out.println("[service] -RETORNO DA ApplyJobService");
        System.out.println(result);
        return result;
    }
    
}
