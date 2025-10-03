package br.com.felipevalboeno.front_gestao_vagas.modules.candidate.controller;

import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import jakarta.servlet.http.HttpSession;
import br.com.felipevalboeno.front_gestao_vagas.modules.candidate.dto.CreateCandidateDTO;
import br.com.felipevalboeno.front_gestao_vagas.modules.candidate.service.AppliedJobsService;
import br.com.felipevalboeno.front_gestao_vagas.modules.candidate.service.ApplyJobService;
import br.com.felipevalboeno.front_gestao_vagas.modules.candidate.service.CandidateService;
import br.com.felipevalboeno.front_gestao_vagas.modules.candidate.service.CreateCandidateService;
import br.com.felipevalboeno.front_gestao_vagas.modules.candidate.service.FindJobsService;

import br.com.felipevalboeno.front_gestao_vagas.modules.candidate.service.ProfileCandidateService;
import br.com.felipevalboeno.front_gestao_vagas.utils.FormatErrorMessage;

@Controller
@RequestMapping("/candidate")
public class CandidateController {

   
    @Autowired
    private ApplyJobService applyJobService;

    @Autowired
    private FindJobsService findJobsService;

    @Autowired
    private ProfileCandidateService profileCandidateService;

    @Autowired
    private CandidateService candidateService;

    @Autowired
    private AppliedJobsService appliedJobsService;

    @Autowired
    private CreateCandidateService createCandidateService;

    // Mapeamento da página de login
    @GetMapping("/login")
    public String login() {
        return "candidate/login";
    }

    // Mapeamento do login
    @PostMapping("/signIn")
    public String signIn(RedirectAttributes redirectAttributes, HttpSession session, String username, String password) {
        try {

            var token = this.candidateService.login(username, password);
            var grants = token.getRoles().stream()
                    .map(role -> new SimpleGrantedAuthority("ROLE_" + role.toString().toUpperCase())).toList();

            UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(null, null, grants);
            auth.setDetails(token.getAccess_token());

            SecurityContextHolder.getContext().setAuthentication(auth);
            SecurityContext securityContext = SecurityContextHolder.getContext();
            session.setAttribute("SPRING_SECURITY_CONTEXT", securityContext);
            session.setAttribute("token", token);

            return "redirect:/candidate/profile";

        }

        catch (HttpClientErrorException e) {
            redirectAttributes.addFlashAttribute("error_message", "Usuário/senha incorretos");
            return "redirect:/candidate/login";

        }
    }

    // Mapeamento da página de perfil
    @GetMapping("/profile")
    @PreAuthorize("hasRole('CANDIDATE')")
    public String profile(Model model) {

        try {

            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            var user = this.profileCandidateService.execute(authentication.getDetails().toString());

            model.addAttribute("user", user);

            return "candidate/profile";

        } catch (HttpClientErrorException e) {
            return "redirect:/candidate/login";
        }

    }

    // Mapeamento da página de vagas
    @GetMapping("/jobs")
    @PreAuthorize("hasRole('CANDIDATE')")
    public String jobs(String filter, Model model) {

        try {
            if (filter != null) {
                // model.addAttribute("jobs", filter);

                var jobs = this.findJobsService.execute(getToken(), filter);
                model.addAttribute("jobs", jobs);
                 


            }
        } catch (HttpClientErrorException ex) {
            return "redirect:/candidate/login";
        }

        return "candidate/jobs";
    }

    @PostMapping("/job/apply")
    @PreAuthorize("hasRole('CANDIDATE')")
    public String applyJob(@RequestParam("jobId") UUID jobId, RedirectAttributes redirectAttributes) {

         // Chama o serviço para aplicar na vaga

        this.applyJobService.execute(getToken(), jobId.toString());

        redirectAttributes.addFlashAttribute("success_message", "Você aplicou para a vaga com sucesso!");

        return "redirect:/candidate/jobs";
    }

    @GetMapping("/create")
    public String create(Model model) {

        model.addAttribute("candidate", new CreateCandidateDTO());

        return "candidate/create";
    }

    @PostMapping("/create")
    public String save(CreateCandidateDTO candidate, Model model, RedirectAttributes redirectAttributes) {

        try {
            this.createCandidateService.execute(candidate);
             redirectAttributes.addFlashAttribute("success_message", "Cadastro realizado com sucesso! Faça login.");
              // Redireciona para a tela de login
            return "redirect:/candidate/login";

        } catch (HttpClientErrorException ex) {

            model.addAttribute("error_message", FormatErrorMessage.formatErrorMessage(ex.getResponseBodyAsString()));
        }

        model.addAttribute("candidate", candidate);
        return "candidate/create";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {


            SecurityContextHolder.getContext().setAuthentication(null);
            SecurityContext securityContext = SecurityContextHolder.getContext();
            session.setAttribute("SPRING_SECURITY_CONTEXT", securityContext);
            session.setAttribute("token", null);

            return "redirect:/candidate/login";
    }

    // Método para obter o token do contexto de segurança
    private String getToken() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication.getDetails().toString();
    }



@GetMapping("/job/applied")
@PreAuthorize("hasRole('CANDIDATE')")
public String appliedJobs(Model model) {
    try {
        var jobs = this.appliedJobsService.execute(getToken());
        model.addAttribute("appliedJobs", jobs);
    } catch (Exception e) {
        model.addAttribute("error_message", "Erro ao buscar vagas aplicadas");
    }
    return "candidate/applied-jobs";
}


}
