package br.com.felipevalboeno.front_gestao_vagas.modules.candidate.service;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import br.com.felipevalboeno.front_gestao_vagas.modules.candidate.dto.JobDTO;

// Lógica para buscar vagas de emprego
@Service
public class FindJobsService {
       @Value("${host.api.gestao.vagas}")
    private String hostApiGestaoVagas;

    // Implementação da busca de vagas com base no filtro fornecido
    public List<JobDTO> execute(String token, String filter) {
        RestTemplate rt = new RestTemplate();
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);

        HttpEntity<Map<String, String>> request = new HttpEntity<>(headers);

        // Construção da URL com o parâmetro de filtro
        String url = hostApiGestaoVagas.concat("/candidate/job");
        UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(url)
                .queryParam("filter", filter);


        // encapsulando uma lista dentro do responseType
        ParameterizedTypeReference<List<JobDTO>> responseType = new ParameterizedTypeReference<List<JobDTO>>() {
            
        
        };

        try {

            var result = rt.exchange(builder.toUriString(), HttpMethod.GET, request, responseType);
         
            
            return result.getBody();
            
        } catch (HttpClientErrorException.Unauthorized ex) {
            throw new HttpClientErrorException(
                    HttpStatus.UNAUTHORIZED, "Token inválido ou expirado");
        }

    }

    public Object findAppliedJobs(String token) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'findAppliedJobs'");
    }
}
