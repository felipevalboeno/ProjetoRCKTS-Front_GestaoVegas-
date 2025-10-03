package br.com.felipevalboeno.front_gestao_vagas.modules.candidate.dto;


import lombok.Data;

@Data
public class AppliedJobResponseDTO {
    private String jobId;
    private String description;
    private String name;
    private String appliedAt;
}

