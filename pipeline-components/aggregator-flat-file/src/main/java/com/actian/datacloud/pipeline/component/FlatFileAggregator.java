package com.actian.datacloud.pipeline.component;

import com.actian.datacloud.pipeline.metadata.PipelineUriBuilder;
import com.actian.datacloud.pipeline.metadata.PipelineUtils;
import org.apache.camel.AggregationStrategy;
import org.apache.camel.Message;
import org.apache.camel.builder.RouteBuilder;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class FlatFileAggregator extends RouteBuilder {

    @Autowired
    FlatFileAggregatorConfig component;

    @Override
    public void configure() throws Exception {
        
        String fromUri = PipelineUriBuilder.fromPipelineUri(component);
        
        String toUri = PipelineUriBuilder.toPipelineUri(component);
        
        log.info("{}[{}] [{}, {}]", component.clazz(), component.urn(), fromUri, toUri);

        from(fromUri).routeId(component.urn())
            //PRE
            .process(exchange -> {
                PipelineUtils.preProcess(exchange, component);
            })
            //Aggregate
            .aggregate((AggregationStrategy) (oldExchange, newExchange) -> {
                // Not the first message
                if (oldExchange != null) {
                    String oldBody = oldExchange.getIn().getBody(String.class);
                    Message newIn = newExchange.getIn();
                    String newBody = newIn.getBody(String.class);
                    newIn.setBody(appendMessages(oldBody, newBody));
                } else {
                    // Let camel automatically set newExchange body to oldExchange body
                }
                return newExchange;
            })
            .constant(true) // aggregate all in queue
            .completionSize(component.completionSize())
            .completionTimeout(component.completionTimeout())
            //POST
            .process(exchange -> {
                String sourceHeader = exchange.getIn().getHeader("source.header", String.class);
                String body = exchange.getIn().getBody(String.class);
                if (StringUtils.isNotBlank(sourceHeader)) body = sourceHeader + body;
                Message out = PipelineUtils.postProcess(exchange, body);
                out.removeHeader("source.header");
            })
            .log("Output: " + simple("${headers}").convertToString())
            .to(toUri);
    }

    protected String appendMessages(String olds, String news) {
        return olds + "\n" + news;
    }

    protected String finalizeMessage(String in) {
        return in;
    }
}
