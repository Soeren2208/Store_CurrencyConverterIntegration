package de.szut.store.Exchangerateservice;

import de.szut.store.exceptionhandling.CurrencyCodeNotFoundException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

@Service
public class ExchangerateService {

    private RestTemplate restTemplate;

    @Value("${exchangerate.api.url}")
    private String url;

    @Value("${exchangerate.api.key}")
    private String apiKey;

    public ExchangerateService(RestTemplateBuilder restTemplateBuilder) {
        this.restTemplate = restTemplateBuilder.build();
    }

    public double convert(String from, String to, Double amount) {
        try{
            return this.restTemplate.getForObject(
                    url + "convert?from={from}&to={to}&amount={amount}&access_key={apiKey}",
                    ResultDto.class,
                    from,
                    to,
                    amount,
                    apiKey
            ).getResult();
        } catch(RestClientException e){
            var body = e.getMessage();
            if (body.contains("invalid_to_currency")) {
                throw new CurrencyCodeNotFoundException("The currencycode " + to + " is invalid");
            }
            throw new RuntimeException(e.getMessage());
        }
    }
}