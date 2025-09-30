package br.com.felipevalboeno.front_gestao_vagas.modules.company.service;

import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import br.com.felipevalboeno.front_gestao_vagas.modules.company.dto.CreateJobsDTO;

@Service
public class CreateJobService {

     @Value("${host.api.gestao.vagas}")
    private String hostApiGestaoVagas;

    public String execute(CreateJobsDTO jobs, String token) {
        // Lógica para criar uma vaga
        RestTemplate rt = new RestTemplate();
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);      
        headers.setBearerAuth(token);
       
        


       HttpEntity<CreateJobsDTO> request = new HttpEntity<>(jobs, headers);

       String url = hostApiGestaoVagas.concat("/company/job/");

        var result = rt.postForObject(url, request, String.class);

        System.out.println("[service] -RETORNO DA ApplyJobService");
        System.out.println(result);
        return result;
    }
    
}
