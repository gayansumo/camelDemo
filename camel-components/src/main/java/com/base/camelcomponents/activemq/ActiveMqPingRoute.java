package com.base.camelcomponents.activemq;

import org.apache.camel.builder.RouteBuilder;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * Smoke test for the ActiveMQ broker: one route sends a message to a queue
 * every 5 seconds, the other consumes it from the same queue and logs it.
 */
@Component
@ConditionalOnProperty(name = "com.base.camelcomponents.activemq.enabled", havingValue = "true", matchIfMissing = true)
public class ActiveMqPingRoute extends RouteBuilder {

    @Override
    public void configure() throws Exception {
        from("timer:ping?period=5000")
                .routeId("activemq-producer")
                .setBody(simple("hello #${exchangeProperty.CamelTimerCounter}"))
                .log("Sending: ${body}")
                .to("activemq:queue:test");

        from("activemq:queue:test")
                .routeId("activemq-consumer")
                .log("Got: ${body}");
    }
}
