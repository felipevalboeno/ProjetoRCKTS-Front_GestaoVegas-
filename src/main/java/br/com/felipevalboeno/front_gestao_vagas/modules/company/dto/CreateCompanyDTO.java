package br.com.felipevalboeno.front_gestao_vagas.modules.company.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CreateCompanyDTO {

    private String name;    
    private String username;
    private String website;
    private String description;
    private String email;
    private String password;
       
}
