package com.currency.mcp.demo.service;

import com.currency.mcp.demo.client.CurrencyClient;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CurrencyService
{
    private final CurrencyClient client;

    public CurrencyService() {
        this.client = new CurrencyClient();
    }

    @Tool(
            name = "convertCurrency",
            description = "Verilen parametrelerle döviz çevirme işlemi yapar. " +
                    "Örn: from='TRY', to='USD', amount=100 → 100 TRY kaç USD eder."
    )
    public ConvertResult convertCurrency(String from, String to, double amount) {
        CurrencyClient.ConvertResponse resp = client.convert(from, to, amount).block();
        if (resp == null || !resp.success()) {
            throw new IllegalStateException("Döviz çevirme başarısız");
        }

        return new ConvertResult(
                resp.query().from(),
                resp.query().to(),
                resp.query().amount(),
                resp.info().quote(),
                resp.result()
        );
    }

    public record ConvertResult(
            String from,
            String to,
            double amount,
            double quote,
            double result
    ) {}


    @Tool(
            name = "getLiveExchangeRates",
            description = "Verilen para birimi için güncel döviz kurlarını getirir. " +
                    "Örn: base='USD' → USD baz alınarak diğer para birimlerinin kurları."
    )

    public LiveRatesResult getLiveExchangeRates(String base) {
        CurrencyClient.LiveResponse resp = client.getLiveRates(base).block();
        if (resp == null || !resp.success()) {
            throw new IllegalStateException("Güncel döviz kurları alınamadı");
        }

        return new LiveRatesResult(
                resp.source(),
                resp.quotes()
        );
    }
    public record LiveRatesResult(
            String base,
            java.util.Map<String, Double> rates
    ) {}

    @Tool(
            name = "getCurrencyHistory",
            description = "Verilen para birimi için geçmiş bir günün döviz kurlarını getirir. " +
                    "Örn: date='2023-01-01', base='USD' → 1 Ocak 2023 için USD baz alınarak diğer para birimlerinin kurları."
    )
    public LiveRatesResult getCurrencyHistory(String date, String base) {
        CurrencyClient.LiveResponse resp = client.getLiveRates(base).block();
        if (resp == null || !resp.success()) {
            throw new IllegalStateException("Geçmiş döviz kurları alınamadı");
        }

        return new LiveRatesResult(
                resp.source(),
                resp.quotes()
        );
    }
    public record HistoryRatesResult(
            String date,
            String base,
            java.util.Map<String, Double> rates
    ) {}
}
