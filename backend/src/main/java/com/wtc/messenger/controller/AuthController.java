package com.wtc.messenger.controller;

import com.wtc.messenger.dto.LoginRequest;
import com.wtc.messenger.dto.LoginResponse;
import com.wtc.messenger.model.*;
import com.wtc.messenger.repository.*;
import com.wtc.messenger.service.AuthService;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@CrossOrigin(origins = "*") // Permite que o app Android conecte sem barrar no CORS
public class AuthController {

    private final AuthService authService;
    private final UserRepository userRepository;
    private final CustomerRepository customerRepository;
    private final MessageRepository messageRepository;
    private final CampaignRepository campaignRepository;
    private final CustomerAuditLogRepository auditLogRepository;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        try {
            LoginResponse response = authService.autenticar(request);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            // Se as credenciais estiverem erradas, devolve o HTTP 401 Unauthorized pro app capturar
            return ResponseEntity.status(401).body(e.getMessage());
        }
    }

    @PostConstruct
    public void popularUsuariosDeTeste() {
        // 1. Popula os clientes de CRM de teste para homologação
        if (customerRepository.count() == 0) {
            // Cliente 1: João
            List<MessageSummary> joaoMsgSummaries = new ArrayList<>();
            MessageSummary joaoMs1 = new MessageSummary();
            joaoMs1.setText("testado");
            joaoMs1.setFromMe(true);
            joaoMs1.setTimestamp(LocalDateTime.of(2026, 5, 19, 20, 5, 6));
            joaoMsgSummaries.add(joaoMs1);

            CustomerDocument joao = new CustomerDocument(
                    "6a0a4e89f4f150f867596c27",
                    "João",
                    "João@teste.com",
                    "ATIVO",
                    100,
                    List.of("VIP"),
                    "premium",
                    new ArrayList<>(List.of("Cliente bom, pagamenos em dia.")),
                    joaoMsgSummaries,
                    new ArrayList<>(),
                    new ArrayList<>()
            );

            // Cliente 2: Ana Silva
            List<MessageSummary> anaMsgSummaries = new ArrayList<>();
            MessageSummary anaMs1 = new MessageSummary();
            anaMs1.setText("como vai?");
            anaMs1.setFromMe(true);
            anaMs1.setTimestamp(LocalDateTime.of(2026, 5, 19, 6, 47, 52));
            anaMsgSummaries.add(anaMs1);

            CustomerDocument ana = new CustomerDocument(
                    "6a0bb67af98f90cbe3ee3017",
                    "Ana Silva",
                    "ana.silva@email.com",
                    "ATIVO",
                    95,
                    List.of("VIP", "Recorr."),
                    "seg_premium",
                    new ArrayList<>(List.of("Cliente super parceira.", "Prefere atendimento via WhatsApp.")),
                    anaMsgSummaries,
                    new ArrayList<>(),
                    new ArrayList<>()
            );

            // Cliente 3: Carlos Souza
            CustomerDocument carlos = new CustomerDocument(
                    "6a0bb68ef98f90cbe3ee3019",
                    "Carlos Souza",
                    "carlos.souza@email.com",
                    "INATIVO",
                    15,
                    List.of("Inadimplente", "Marketing"),
                    "seg_recuperacao",
                    new ArrayList<>(List.of("Aguardando retorno sobre boleto atrasado.", "Aguardando retorno sobre boleto atrasado dia 24.")),
                    new ArrayList<>(),
                    new ArrayList<>(),
                    new ArrayList<>()
            );

            // Cliente 4: Trevisan
            List<MessageSummary> trevisanMsgSummaries = new ArrayList<>();
            MessageSummary trMs1 = new MessageSummary();
            trMs1.setText("Olá! Consegue me enviar o escopo do projeto hoje?");
            trMs1.setFromMe(false);
            trMs1.setTimestamp(LocalDateTime.of(2026, 5, 19, 12, 0, 0));
            trevisanMsgSummaries.add(trMs1);

            MessageSummary trMs2 = new MessageSummary();
            trMs2.setText("Claro! Já estou finalizando os ajustes e te envio em breve.");
            trMs2.setFromMe(true);
            trMs2.setTimestamp(LocalDateTime.of(2026, 5, 19, 12, 15, 0));
            trevisanMsgSummaries.add(trMs2);

            List<CampaignSummary> trevisanCampaignSummaries = new ArrayList<>();
            CampaignSummary trCs1 = new CampaignSummary();
            trCs1.setTitle("Campanha Promocional - Sprint 2 Upgrade");
            trCs1.setStatus("LIDA");
            trCs1.setSentAt(LocalDateTime.of(2026, 5, 15, 17, 0, 0));
            trevisanCampaignSummaries.add(trCs1);

            List<TaskSummary> trevisanTaskSummaries = new ArrayList<>();
            TaskSummary trTs1 = new TaskSummary();
            trTs1.setTitle("Ajustar pipeline de deploy e homologar CRM");
            trTs1.setPriority("ALTA");
            trTs1.setDueDate(LocalDateTime.of(2026, 5, 20, 21, 0, 0));
            trevisanTaskSummaries.add(trTs1);

            TaskSummary trTs2 = new TaskSummary();
            trTs2.setTitle("Retornar ligação para feedback do cliente");
            trTs2.setPriority("MEDIA");
            trTs2.setDueDate(LocalDateTime.of(2026, 5, 22, 13, 0, 0));
            trevisanTaskSummaries.add(trTs2);

            CustomerDocument trevisan = new CustomerDocument(
                    "6a0c05a62ca4570231c45991",
                    "Trevisan",
                    "trevisan.tech@outlook.com",
                    "ATIVO",
                    95,
                    List.of("VIP", "Recorr."),
                    null,
                    new ArrayList<>(List.of("Conversa inicial sobre a proposta do CRM efetuada com sucesso.")),
                    trevisanMsgSummaries,
                    trevisanCampaignSummaries,
                    trevisanTaskSummaries
            );

            customerRepository.saveAll(List.of(joao, ana, carlos, trevisan));
            System.out.println("[WTC] 4 Clientes CRM semeados com sucesso no MongoDB!");
        }

        // 2. Popula os usuários de login
        if (userRepository.count() == 0) {
            UserDocument admin = new UserDocument(
                    "6a0c787f94c15325e30db86e",
                    "admin@wtc.com",
                    "1234",
                    "ADMIN_CRM",
                    null
            );
            UserDocument cliente = new UserDocument(
                    "6a0c787f94c15325e30db86f",
                    "cliente@wtc.com",
                    "1234",
                    "CLIENTE",
                    "6a0a4e89f4f150f867596c27"
            );
            userRepository.saveAll(List.of(admin, cliente));
            System.out.println("[WTC] Usuários de login de teste semeados com sucesso no MongoDB!");
        }

        // 3. Popula o histórico de mensagens no MongoDB se estiver vazio
        if (messageRepository.count() == 0) {
            List<MessageDocument> seedMessages = List.of(
                new MessageDocument("6a0a4eeef4f150f867596c28", "Alerta de Desconto", "Salve! Peças e upgrades com 20% de desconto hoje.", "", null, null, "enviado", "sistema_gerente", "6a0a4e89f4f150f867596c27", false, LocalDateTime.of(2026, 5, 17, 23, 27, 42)),
                new MessageDocument("6a0b49594c297ef4e791d8d2", "Mensagem do App", "blz", "", null, null, "lido", "operador_app", "6a0a4e89f4f150f867596c27", false, LocalDateTime.of(2026, 5, 18, 17, 16, 9)),
                new MessageDocument("6a0b4a584c297ef4e791d8d4", "Mensagem do App", "valeu entao", "", null, null, "lido", "operador_app", "6a0a4e89f4f150f867596c27", false, LocalDateTime.of(2026, 5, 18, 17, 20, 24)),
                new MessageDocument("6a0b551224096f97b70340c9", "Resposta do Cliente", "curtiu??", "", null, null, "enviado", "6a0a4e89f4f150f867596c27", "operador_app", false, LocalDateTime.of(2026, 5, 18, 18, 6, 10)),
                new MessageDocument("6a0b56df9c55092be4cc0ebf", "Resposta do Cliente", "Opa, testando o fluxo direto na rota certa!", "", null, null, "enviado", "6a0a4e89f4f150f867596c27", "6a0a4e89f4f150f867596c27", false, LocalDateTime.of(2026, 5, 18, 18, 13, 51)),
                new MessageDocument("6a0b59863da1e33009ad6da5", "Resposta do Cliente", "Coisa boa!", "", null, null, "lido", "6a0a4e89f4f150f867596c27", "6a0a4e89f4f150f867596c27", false, LocalDateTime.of(2026, 5, 18, 18, 25, 10)),
                new MessageDocument("6a0b5a273da1e33009ad6da6", "Resposta do Cliente", "obrigado ai", "", null, null, "lido", "6a0a4e89f4f150f867596c27", "6a0a4e89f4f150f867596c27", false, LocalDateTime.of(2026, 5, 18, 18, 27, 51)),
                new MessageDocument("6a0b66bbf98f90cbe3ee3011", "Mensagem do App", "Por nada!", "", null, null, "enviado", "operador_app", "6a0a4e89f4f150f867596c27", false, LocalDateTime.of(2026, 5, 18, 19, 21, 31)),
                new MessageDocument("6a0ba6a0f98f90cbe3ee3012", "Mensagem do App", "qualquer coisa te aviso", "", null, null, "lido", "operador_app", "6a0a4e89f4f150f867596c27", false, LocalDateTime.of(2026, 5, 18, 23, 54, 8)),
                new MessageDocument("6a0ba81cf98f90cbe3ee3015", "Resposta do Cliente", "pode deixar.", "", null, null, "enviado", "6a0a4e89f4f150f867596c27", "6a0a4e89f4f150f867596c27", false, LocalDateTime.of(2026, 5, 19, 0, 0, 28)),
                new MessageDocument("6a0ba84ff98f90cbe3ee3016", "Resposta do Cliente", "aviso sim", "", null, null, "enviado", "6a0a4e89f4f150f867596c27", "6a0a4e89f4f150f867596c27", false, LocalDateTime.of(2026, 5, 19, 0, 1, 19)),
                new MessageDocument("6a0c066d2ca4570231c45992", "Mensagem do App", "Bom dia.", "", null, null, "enviado", "operador_app", "6a0bb67af98f90cbe3ee3017", false, LocalDateTime.of(2026, 5, 19, 6, 42, 53)),
                new MessageDocument("6a0c0798715c17e9b72a618e", "Mensagem do App", "como vai?", "", null, null, "enviado", "operador_app", "6a0bb67af98f90cbe3ee3017", false, LocalDateTime.of(2026, 5, 19, 6, 47, 52)),
                new MessageDocument("6a0cc2722c0514edaac4f082", "Mensagem do App", "obrigado!", "", null, null, "enviado", "operador_app", "6a0a4e89f4f150f867596c27", false, LocalDateTime.of(2026, 5, 19, 20, 5, 6))
            );
            messageRepository.saveAll(seedMessages);
            System.out.println("[WTC] Histórico de 14 mensagens semeado com sucesso no MongoDB!");
        }

        // 4. Popula as campanhas de demonstração
        if (campaignRepository.count() == 0) {
            Campaign c1 = new Campaign();
            c1.setId("6a0c6c3cef430f47f6951bdd");
            c1.setTitle("Summit RIo 2026");
            c1.setBody("As mentes que lideram o futuro da inovação e dos negócios estarão no palco do Riocentro, de 8 a 11 de Junho.\n\nConheça os fundadores, CEOs e visionários globais que vão ditar as próximas tendências de mercado.");
            c1.setSegmentId("TODOS");
            c1.setSenderId("admin_crm");
            c1.setImageUrl("https://rio.websummit.com/wp-media/2023/05/Centre-Stage-during-the-opening-night-of-Web-Summit-Rio-2023-at-Riocentro-in-Rio-de-Janeiro-Brazil.jpg");
            c1.setSentAt(LocalDateTime.of(2026, 5, 19, 13, 57, 16));

            Campaign c2 = new Campaign();
            c2.setId("6a0c6cedef430f47f6951bde");
            c2.setTitle("Boleto já disponivel!");
            c2.setBody("Seu boleto já pode ser pago, confira.");
            c2.setSegmentId("INATIVO");
            c2.setSenderId("admin_crm");
            c2.setImageUrl("https://i.imgur.com/KBW5udC.png");
            c2.setSentAt(LocalDateTime.of(2026, 5, 19, 14, 0, 13));

            Campaign c3 = new Campaign();
            c3.setId("6a0c6e14ef430f47f6951bdf");
            c3.setTitle("Atualização das Diretrizes Internas");
            c3.setBody("Olá! 👋\n\nInformamos que nossas políticas e diretrizes internas foram atualizadas para melhorar a organização, segurança e qualidade dos nossos serviços.\n\nPedimos que todos os colaboradores revisem as novas informações e estejam atentos às mudanças que passam a valer a partir desta semana.\n\nEm caso de dúvidas, entre em contato com a equipe responsável.\n\nAgradecemos pela colaboração! 🚀");
            c3.setSegmentId("TODOS");
            c3.setSenderId("admin_crm");
            c3.setImageUrl("https://cdn.discordapp.com/attachments/857263560831664201/1506296568817389723/a.png?ex=6a0dbf7f&is=6a0c6dff&hm=eea05b4f10b7961ee607de4ec0005e89b0e63c997521d26548569758995327b2&");
            c3.setSentAt(LocalDateTime.of(2026, 5, 19, 14, 5, 8));

            campaignRepository.saveAll(List.of(c1, c2, c3));
            System.out.println("[WTC] 3 Campanhas de CRM semeadas com sucesso no MongoDB!");
        }

        // 5. Popula os logs de auditoria do CRM para Governança
        if (auditLogRepository.count() == 0) {
            List<CustomerAuditLog> seedLogs = List.of(
                new CustomerAuditLog("6a0bbf1dc71d625d7caffd4f", "6a0a4e89f4f150f867596c27", "ADD_NOTE", "operador_app", "Nova anotação adicionada: Cliente criado para testes no Postman, e testado", LocalDateTime.of(2026, 5, 19, 1, 38, 37)),
                new CustomerAuditLog("6a0bc021c71d625d7caffd57", "6a0a4e89f4f150f867596c27", "ADD_NOTE", "operador_app", "Nova anotação adicionada: Anotação de teste enviada direto pelo Postman!", LocalDateTime.of(2026, 5, 19, 1, 42, 57)),
                new CustomerAuditLog("6a0bc1b2c71d625d7caffd58", "6a0bb68ef98f90cbe3ee3019", "ADD_NOTE", "operador_app", "Nova anotação adicionada: Aguardando retorno sobre boleto atrasado dia 24.", LocalDateTime.of(2026, 5, 19, 1, 49, 38)),
                new CustomerAuditLog("6a0bc2d5c71d625d7caffd59", "6a0a4e89f4f150f867596c27", "ADD_NOTE", "operador_app", "Nova anotação adicionada: Cliente bom, pagamenos em dia.", LocalDateTime.of(2026, 5, 19, 1, 54, 29)),
                new CustomerAuditLog("6a0bc8cb20ae1d2788eff402", "6a0bc8bc20ae1d2788eff401", "DELETE_CUSTOMER", "operador_app", "Cliente excluído do sistema. Nome: Lucas Souza", LocalDateTime.of(2026, 5, 19, 2, 19, 55))
            );
            auditLogRepository.saveAll(seedLogs);
            System.out.println("[WTC] 5 Logs de Auditoria do CRM semeados com sucesso no MongoDB!");
        }
    }
}