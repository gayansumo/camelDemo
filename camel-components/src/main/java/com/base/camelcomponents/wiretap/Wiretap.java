package com.base.camelcomponents.wiretap;

import org.apache.camel.Exchange;
import org.apache.camel.Message;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.model.dataformat.JsonLibrary;
import org.apache.camel.support.DefaultMessage;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.Date;

@Component
@ConditionalOnProperty(name = "com.base.camelcomponents.wiretap.enabled", havingValue = "true", matchIfMissing = true)
public class Wiretap extends RouteBuilder {

    // Camel endpoint; the broker address comes from spring.activemq.broker-url
    public static final String ACTIVEMQ_URI = "activemq:queue:%s";
    public static final String SENDER = "sender";
    public static final String RECIEVER = "reciever";
    public static final String AUDIT_TRANSACTION_ROUTE = "direct:audit-transaction";
    public static final String AUDIT = "audit_transactions";

    @Override
    public void configure() throws Exception {

        fromF(ACTIVEMQ_URI, SENDER)
                .unmarshal().json(JsonLibrary.Jackson, TransactionDto.class)
                .process(this::enrichWeatherDto)
                .marshal().json(JsonLibrary.Jackson, TransactionDto.class)
                .toF(ACTIVEMQ_URI, RECIEVER)
                .log("WireTap Example : ${body}")

        ;
    }

    private void enrichWeatherDto(Exchange exchange) {
        TransactionDto dto = exchange.getMessage().getBody(TransactionDto.class);
        dto.setTransactionDate(new Date().toString());

        Message message = new DefaultMessage(exchange);
        message.setBody(dto);
        exchange.setMessage(message);
    }
}
