package br.com.felipevalboeno.front_gestao_vagas.modules.company.controller;

import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import br.com.felipevalboeno.front_gestao_vagas.modules.company.dto.CreateCompanyDTO;
import br.com.felipevalboeno.front_gestao_vagas.modules.company.dto.CreateJobsDTO;
import br.com.felipevalboeno.front_gestao_vagas.modules.company.service.CreateCompanyService;
import br.com.felipevalboeno.front_gestao_vagas.modules.company.service.CreateJobService;
import br.com.felipevalboeno.front_gestao_vagas.modules.company.service.ListAllJobsCompanyService;
import br.com.felipevalboeno.front_gestao_vagas.modules.company.service.LoginCompanyService;
import br.com.felipevalboeno.front_gestao_vagas.utils.FormatErrorMessage;
import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/company")
public class CompanyController {

    
     @Value("${host.api.gestao.vagas}")
        private String hostApiGestaoVagas;

    @Autowired
    private LoginCompanyService loginCompanyService;

    @Autowired
    private CreateCompanyService createCompanyService;

    @Autowired
    private CreateJobService createJobService;

    @Autowired
    private ListAllJobsCompanyService listAllJobsCompanyService;

    // Mapeamento do login
    @PostMapping("/signIn")
    public String signIn(RedirectAttributes redirectAttributes, HttpSession session, String username, String password, CreateCompanyDTO createCompanyDTO) {
        try {
       
        

            var token = this.loginCompanyService.execute(username, password);
            System.out.println(token);
            var grants = token.getRoles().stream()
                    .map(role -> new SimpleGrantedAuthority("ROLE_" + role.toString().toUpperCase())).toList();

            UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(null, null, grants);
            auth.setDetails(token.getAccess_token());

            SecurityContextHolder.getContext().setAuthentication(auth);
            SecurityContext securityContext = SecurityContextHolder.getContext();
            session.setAttribute("SPRING_SECURITY_CONTEXT", securityContext);
            session.setAttribute("token", token);

            return "redirect:/company/jobs";

        }

        catch (HttpClientErrorException e) {
            redirectAttributes.addFlashAttribute("error_message", "Usuário/senha incorretos");
            return "redirect:/company/login";

        }
    }

    @GetMapping("/jobs")
    @PreAuthorize("hasRole('COMPANY')")
    public String jobs(Model model) {
        model.addAttribute("jobs", new CreateJobsDTO());
      
        return "company/jobs";
    }

    

    @GetMapping("/jobs/list")
    @PreAuthorize("hasRole('COMPANY')")
    public String list(Model model) {

        var result = this.listAllJobsCompanyService.execute(getToken());
        model.addAttribute("jobs", result);

        return "company/list";
    }

    @PostMapping("/jobs")
    @PreAuthorize("hasRole('COMPANY')")
    public String createJobs(CreateJobsDTO jobs, Model model) {
        try {
            var result = this.createJobService.execute(jobs, getToken());
        model.addAttribute("jobs", result);
        return "redirect:/company/jobs/list";
        } catch (Exception e) {
            return "redirect:/company/jobs";
        }
    }

    // Mapeamento da criação de empresa

    @GetMapping("/create")
    public String create(Model model) {
        model.addAttribute("company", new CreateCompanyDTO());
        return "company/create";
    }

    @PostMapping("/create")
    public String save(Model model, CreateCompanyDTO createCompanyDTO, RedirectAttributes redirectAttributes) {
        try {
            this.createCompanyService.execute(createCompanyDTO);
        
        
            // model.addAttribute("company", new CreateCompanyDTO());
            // Mensagem de sucesso (opcional, para exibir no login)
            redirectAttributes.addFlashAttribute("success_message", "Cadastro realizado com sucesso! Faça login.");

            // Redireciona para a tela de login
            return "redirect:/company/login";

        } catch (HttpClientErrorException e) {
            model.addAttribute("error_message", FormatErrorMessage.formatErrorMessage(e.getResponseBodyAsString()));
            model.addAttribute("company", createCompanyDTO);
        }

        return "company/create";
    }

    @GetMapping("/login")
    public String login() {
        return "company/login";
    }

    // Método para obter o token do contexto de segurança
    private String getToken() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication.getDetails().toString();
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {

        SecurityContextHolder.getContext().setAuthentication(null);
        SecurityContext securityContext = SecurityContextHolder.getContext();
        session.setAttribute("SPRING_SECURITY_CONTEXT", securityContext);
        session.setAttribute("token", null);

        return "redirect:/company/login";
    }

    @PostMapping("/jobs/delete")
    @PreAuthorize("hasRole('COMPANY')")
    public String deleteJob(UUID jobId, RedirectAttributes redirectAttributes) {
        try {
            RestTemplate restTemplate = new RestTemplate();
           String url = hostApiGestaoVagas.concat("/company/job/" + jobId);
            //String url = "http://3.139.102.156:8080/company/job/company/" + jobId; // backend
            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(getToken());
            HttpEntity<Void> request = new HttpEntity<>(headers);

            restTemplate.exchange(url, HttpMethod.DELETE, request, Void.class);

            // mensagem de sucesso
            redirectAttributes.addFlashAttribute("success_message", "Vaga removida com sucesso!");
        } catch (Exception e) {
            // mensagem de erro
            redirectAttributes.addFlashAttribute("error_message", "Erro ao remover a vaga: " + e.getMessage());
        }

        return "redirect:/company/jobs/list";
    }





}
