package com.actian.datacloud.pipeline.component;

import com.actian.datacloud.pipeline.metadata.PipelineUriBuilder;
import com.actian.datacloud.pipeline.metadata.PipelineUtils;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import org.apache.camel.AggregationStrategy;
import org.apache.camel.Message;
import org.apache.camel.builder.RouteBuilder;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class JsonAggregator extends RouteBuilder implements InitializingBean {

    @Autowired
    JsonAggregatorConfig component;
    
    final ObjectMapper mapper = new ObjectMapper().configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    
    public void afterPropertiesSet() {
        if (component.prettyPrint()) mapper.enable(SerializationFeature.INDENT_OUTPUT);
    }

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
            //AGGREGATE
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
                String body = finalizeMessage(exchange.getIn().getBody(String.class));
                PipelineUtils.postProcess(exchange, body);
            })
            .log("Output: " + simple("${headers}").convertToString())
            .to(toUri);
    }

    protected String appendMessages(String olds, String news) {
        return olds + "," + news;
    }

    protected String finalizeMessage(String in) {
        String jsonString;
        if (StringUtils.isNotBlank(component.parentNode())) {
            jsonString = "{\"" + component.parentNode() + "\":[" + in + "]}";
        } else {
            jsonString = "[" + in + "]";
        }
        if (component.prettyPrint()) {
            try {
                JsonNode jsonNode = mapper.readTree(jsonString);
                return mapper.writeValueAsString(jsonNode);
            } catch (Exception ex) {
                log.error("", ex);
            }
        }
        return jsonString;
    }
}
