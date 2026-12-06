package br.com.itau.TransacaoAPI.controller;

import br.com.itau.TransacaoAPI.dto.StatisticResponse;
import br.com.itau.TransacaoAPI.service.StatisticService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/estatistica")
@Tag(name = "Estatísticas")
public class StatisticController {
    private final StatisticService statisticService;

    public StatisticController(StatisticService statisticService) {
        this.statisticService = statisticService;
    }

    @GetMapping
    @Operation(summary = "Consultar estatísticas da janela recente")
    public StatisticResponse getStatistics() {
        return statisticService.calculate();
    }
}
