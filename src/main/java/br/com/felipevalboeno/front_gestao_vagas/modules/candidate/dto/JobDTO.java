package br.com.felipevalboeno.front_gestao_vagas.modules.candidate.dto;

import java.time.LocalDateTime;
import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class JobDTO {

    private UUID id;
    private String benefits;
    private String description;
    private String companyId;
    private String level;
    private LocalDateTime createdAt;

   
}
