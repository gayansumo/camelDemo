package com.base.camelcomponents.seda;

import org.apache.camel.LoggingLevel;
import org.apache.camel.Message;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.support.DefaultMessage;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.Date;

import static java.util.concurrent.TimeUnit.SECONDS;

@Component
@ConditionalOnProperty(name = "com.base.camelcomponents.seda.enabled", havingValue = "true", matchIfMissing = true)
public class SedaRoute extends RouteBuilder {

    @Override
    public void configure() throws Exception {
        from("timer:ping?period=200")
                .process(exchange -> {
                    Message message = new DefaultMessage(exchange);
                    message.setBody(new Date());
                    exchange.setMessage(message);
                })
                .to("seda:weightLifter?concurrentConsumers=5");

        // Every 2 s: the single SEDA consumer only takes the next message
        // once complexProcess has finished the previous one.
        from("seda:weightLifter")
                .log("Took from queue (created ${body})")
                .to("direct:complexProcess");

        from("direct:complexProcess")
                .log("Start processing (created ${body})")   // every 2 s
                .process((exchange -> {
                    SECONDS.sleep(2);
                }))
                .log(LoggingLevel.ERROR, "${body}")           // every 2 s, after the sleep
                .end();
    }
}
