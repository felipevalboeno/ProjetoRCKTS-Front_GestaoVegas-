package br.com.felipevalboeno.front_gestao_vagas.modules.candidate.service;


import java.util.UUID;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;



@Service
public class ApplyJobService {

    public String execute(String token, String  idJob) {
        
        RestTemplate rt = new RestTemplate();
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);      
        headers.setBearerAuth(token);
       
        
        //HttpEntity<UUID> request = new HttpEntity<>(UUID.fromString(idJob), headers);

       HttpEntity<UUID> request = new HttpEntity<>(UUID.fromString(idJob), headers);

        var result = rt.postForObject("http://3.139.102.156:8080/candidate/job/apply", request, String.class);

        System.out.println("[service] -RETORNO DA ApplyJobService");
        System.out.println(result);
        return result;
    }
    
}
