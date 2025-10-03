package br.com.felipevalboeno.front_gestao_vagas.modules.candidate.service;



import java.util.Arrays;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;

import br.com.felipevalboeno.front_gestao_vagas.modules.candidate.dto.AppliedJobResponseDTO;

@Service
public class AppliedJobsService {

   @Value("${host.api.gestao.vagas}")
    private String apiBaseUrl;

    private final RestTemplate restTemplate = new RestTemplate();

    public List<AppliedJobResponseDTO> execute(String token) {
        String url = apiBaseUrl + "/candidate/job/applied"; // endpoint JSON do backend

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + token);

        HttpEntity<Void> entity = new HttpEntity<>(headers);

        ResponseEntity<AppliedJobResponseDTO[]> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                entity,
                AppliedJobResponseDTO[].class
        );

        return Arrays.asList(response.getBody());
    }
}
