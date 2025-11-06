package com.currency.mcp.demo;

import com.currency.mcp.demo.service.CurrencyService;
import org.springframework.ai.support.ToolCallbacks;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.util.List;

@SpringBootApplication
public class DemoApplication
{

    public static void main(String[] args)
    {
        SpringApplication.run(DemoApplication.class, args);
    }

    @Bean
    public List<ToolCallback> currencyTools(CurrencyService currencyService) {
        return List.of(ToolCallbacks.from(currencyService));
    }

}
