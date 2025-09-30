package br.com.felipevalboeno.front_gestao_vagas.modules.company.service;



import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import br.com.felipevalboeno.front_gestao_vagas.modules.candidate.dto.JobDTO;

@Service
public class ListAllJobsCompanyService {

     @Value("${host.api.gestao.vagas}")
    private String hostApiGestaoVagas;

    public List<JobDTO> execute(String token) {
        // Lógica para listar todas as vagas de uma empresa
        // Isso pode envolver chamar um repositório ou fazer uma solicitação HTTP a um serviço externo
        RestTemplate rt = new RestTemplate();
        org.springframework.http.HttpHeaders headers = new org.springframework.http.HttpHeaders();
        headers.setBearerAuth(token);

        HttpEntity<Object> httpEntity = new HttpEntity(headers);

        ParameterizedTypeReference<List<JobDTO>> responseType = new ParameterizedTypeReference<List<JobDTO>>() {

        };

        String url = hostApiGestaoVagas.concat("/company/job/");

        var result = rt.exchange(url, org.springframework.http.HttpMethod.GET,
         httpEntity, responseType).getBody();


         return result;
    }
    
}

