package com.currency.mcp.demo.client;

import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Component
public class CurrencyClient
{
    private final WebClient currencyWebClient;
    private static final String BASE_URL = "https://api.apilayer.com/currency_data";

    private static final String apiKey =  "RRin8QAwQzYA34u9szP2twY450ZJlBVo";

    public CurrencyClient() {
        this.currencyWebClient = WebClient.builder()
                .baseUrl(BASE_URL)
                .defaultHeader("apikey", apiKey)
                .build();
    }

    public Mono<ConvertResponse> convert(String from, String to, double amount) {
        return currencyWebClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/convert")
                        .queryParam("from", from)
                        .queryParam("to", to)
                        .queryParam("amount", amount)
                        .build())
                .retrieve()
                .bodyToMono(ConvertResponse.class);
    }

    public record ConvertResponse(
            boolean success,
            Query query,
            Info info,
            double result
    ) {
        public record Query(String from, String to, double amount) {}
        public record Info(double quote,long timestamp) {}
    }

    public Mono<LiveResponse> getLiveRates(String base) {
        return currencyWebClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/live")
                        .queryParam("source", base)
                        .build())
                .retrieve()
                .bodyToMono(LiveResponse.class);
    }
    public record LiveResponse(
            boolean success,
            String source,
            long timestamp,
            java.util.Map<String, Double> quotes
    ) {}
    public Mono<HistoricalResponse> getHistoricalRates(String date, String base) {
        return currencyWebClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/historical" + date)
                        .queryParam("source", base)
                        .build())
                .retrieve()
                .bodyToMono(HistoricalResponse.class);
    }
    public record HistoricalResponse(
            boolean success,
            String source,
            long timestamp,
            java.util.Map<String, Double> quotes
    ) {}
}
