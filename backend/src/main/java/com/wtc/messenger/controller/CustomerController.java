package com.wtc.messenger.controller;

import com.wtc.messenger.model.CustomerDocument;
import com.wtc.messenger.service.CustomerService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/customers")
@CrossOrigin(origins = "*") // Permite que o app Android se conecte sem erro de CORS
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    // POST http://localhost:8080/api/customers (Salvar/Cadastrar Cliente)
    @PostMapping
    public ResponseEntity<CustomerDocument> createCustomer(@RequestBody CustomerDocument customer) {
        return ResponseEntity.ok(customerService.saveCustomer(customer));
    }

    // GET http://localhost:8080/api/customers (Listar e filtrar para o CRM do app)
    // Suporta: /api/customers?name=Ana&tag=VIP&status=ATIVO
    @GetMapping
    public ResponseEntity<List<CustomerDocument>> getCustomers(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String tag,
            @RequestParam(required = false) String status) {

        // Se houver algum parâmetro, passamos para o serviço filtrar, senão traz todos
        if (name != null || tag != null || status != null) {
            return ResponseEntity.ok(customerService.getCustomersByFilters(name, tag, status));
        }
        return ResponseEntity.ok(customerService.getAllCustomers());
    }

    // GET http://localhost:8080/api/customers/{id} (Perfil 360° do cliente)
    @GetMapping("/{id}")
    public ResponseEntity<CustomerDocument> getCustomerById(@PathVariable String id) {
        return ResponseEntity.ok(customerService.getCustomerById(id));
    }

    // PATCH http://localhost:8080/api/customers/{id}/notes (Atualizar/Adicionar anotação rápida)
    // Usamos Map<String, String> para ler {"note": "Texto da anotação"} enviado pelo Jetpack Compose
    @PatchMapping("/{id}/notes")
    public ResponseEntity<CustomerDocument> addNote(@PathVariable String id, @RequestBody Map<String, String> body) {
        String note = body.get("note");
        return ResponseEntity.ok(customerService.addNoteToCustomer(id, note));
    }

    // DELETE http://localhost:8080/api/customers/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCustomer(@PathVariable String id) {
        customerService.deleteCustomer(id);
        return ResponseEntity.noContent().build();
    }
}