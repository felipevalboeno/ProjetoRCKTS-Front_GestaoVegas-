package br.com.felipevalboeno.front_gestao_vagas.modules.candidate.dto;


import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

import lombok.Data;

@Data
public class AppliedJobResponseDTO {
    private String jobId;
    private String description;
    private String name;
    private String appliedAt;

   public void setAppliedAt(String appliedAt) {
        // converte a string para LocalDateTime (sem fuso)
        LocalDateTime localDateTime = LocalDateTime.parse(appliedAt);

        // aplica o fuso horário de São Paulo
        ZonedDateTime zonedDateTime = localDateTime.atZone(ZoneId.of("UTC"))
                                                  .withZoneSameInstant(ZoneId.of("America/Sao_Paulo"));

        // formata só a data
        this.appliedAt = zonedDateTime.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
    }
}

