package com.wtc.messenger.service;

import com.wtc.messenger.model.CustomerAuditLog;
import com.wtc.messenger.model.CustomerDocument;
import com.wtc.messenger.repository.CustomerRepository;
import com.wtc.messenger.repository.CustomerAuditLogRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final CustomerAuditLogRepository auditLogRepository;

    // Injeção de dependências via construtor
    public CustomerService(CustomerRepository customerRepository, CustomerAuditLogRepository auditLogRepository) {
        this.customerRepository = customerRepository;
        this.auditLogRepository = auditLogRepository;
    }

    // Salvar ou Cadastrar cliente
    public CustomerDocument saveCustomer(CustomerDocument customer) {
        return customerRepository.save(customer);
    }

    // Listar todos sem filtro
    public List<CustomerDocument> getAllCustomers() {
        return customerRepository.findAll();
    }

    // Buscar por ID (Perfil 360)
    public CustomerDocument getCustomerById(String id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Cliente não encontrado com o ID: " + id));
    }

    // Excluir cliente e registrar log de auditoria
    public void deleteCustomer(String id) {
        try {
            // 1. Busca o cliente antes de remover para registrar os detalhes no log de auditoria
            CustomerDocument customer = customerRepository.findById(id).orElse(null);
            String customerName = (customer != null) ? customer.getName() : "Desconhecido";

            // 2. Remove o registro do banco de dados
            customerRepository.deleteById(id);

            // 3. Registro do log de auditoria de exclusão para fins de governança
            CustomerAuditLog log = new CustomerAuditLog();
            log.setCustomerId(id);
            log.setAction("DELETE_CUSTOMER");
            log.setOperatorId("operador_app");
            log.setDetails("Cliente excluído do sistema. Nome: " + customerName);
            log.setTimestamp(LocalDateTime.now());

            auditLogRepository.save(log);
        } catch (Exception e) {
            System.err.println("Falha ao registrar log de auditoria de exclusão: " + e.getMessage());
        }
    }

    // Adicionar nota rápida ao cadastro do cliente com registro automático de auditoria
    public CustomerDocument addNoteToCustomer(String id, String note) {
        CustomerDocument customer = getCustomerById(id);

        // Inicializa a lista de notas caso esteja nula
        if (customer.getNotes() == null) {
            customer.setNotes(new ArrayList<>());
        }

        // Adiciona a nova nota ao histórico
        customer.getNotes().add(note);

        // Persiste as alterações do cliente no banco de dados
        CustomerDocument savedCustomer = customerRepository.save(customer);

        // Fluxo de geração e persistência de log de auditoria
        try {
            CustomerAuditLog log = new CustomerAuditLog();
            log.setCustomerId(id);
            log.setAction("ADD_NOTE");
            log.setOperatorId("operador_app");
            log.setDetails("Nova anotação adicionada: " + note);
            log.setTimestamp(LocalDateTime.now());

            auditLogRepository.save(log);
        } catch (Exception e) {
            // Registro de falha na gravação do log
            System.err.println("Falha ao registrar log de auditoria: " + e.getMessage());
        }

        return savedCustomer;
    }

    public List<CustomerDocument> getCustomersByFilters(String name, String tag, String status) {
        List<CustomerDocument> allCustomers = customerRepository.findAll();

        // Aplicação de filtros dinâmicos em memória
        return allCustomers.stream()
                .filter(c -> name == null || (c.getName() != null && c.getName().toLowerCase().contains(name.toLowerCase())))
                .filter(c -> tag == null || (c.getTags() != null && c.getTags().stream().anyMatch(t -> t.equalsIgnoreCase(tag))))
                .filter(c -> status == null || (c.getStatus() != null && c.getStatus().equalsIgnoreCase(status)))
                .collect(Collectors.toList());
    }
}