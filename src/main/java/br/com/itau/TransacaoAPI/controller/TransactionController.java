package br.com.itau.TransacaoAPI.controller;

import br.com.itau.TransacaoAPI.dto.TransactionRequest;
import br.com.itau.TransacaoAPI.model.Transaction;
import br.com.itau.TransacaoAPI.service.TransactionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/transacao")
@Tag(name = "Transações")
public class TransactionController {
    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @PostMapping
    @Operation(summary = "Registrar uma transação")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Transação aceita"),
        @ApiResponse(responseCode = "400", description = "JSON inválido ou campos obrigatórios ausentes"),
        @ApiResponse(responseCode = "422", description = "Valor negativo ou data no futuro")
    })
    public ResponseEntity<Void> create(@Valid @RequestBody TransactionRequest request) {
        Transaction transaction = new Transaction(request.valor(), request.dataHora());
        return ResponseEntity.status(transactionService.addTransaction(transaction) ? 201 : 422).build();
    }

    @DeleteMapping
    @Operation(summary = "Limpar as transações em memória")
    public ResponseEntity<Void> clear() {
        transactionService.clear();
        return ResponseEntity.ok().build();
    }
}
