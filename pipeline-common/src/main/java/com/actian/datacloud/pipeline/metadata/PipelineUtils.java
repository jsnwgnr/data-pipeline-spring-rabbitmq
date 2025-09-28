package com.actian.datacloud.pipeline.metadata;

import java.util.regex.Pattern;
import lombok.extern.slf4j.Slf4j;
import org.apache.camel.Exchange;
import org.apache.camel.Message;
import org.apache.camel.component.springrabbit.SpringRabbitMQConstants;
import org.apache.commons.lang3.StringUtils;

@Slf4j
public class PipelineUtils {
    
    final static Pattern urnPattern = Pattern.compile("^tenant[.][a-zA-Z0-9\\-]+[.][a-z]+[.][a-zA-Z0-9\\-]+$");
    
    public final static String validateComponentConfig(ComponentConfig component) {
        if (!urnPattern.matcher(component.urn()).matches()) {
            throw new IllegalArgumentException("Invalid component urn: " + component.urn());
        }
        if (component instanceof SourceConfig || component instanceof RouterConfig || StringUtils.isNotBlank(component.routeTo())) {
            if (!urnPattern.matcher(component.routeTo()).matches()) throw new IllegalArgumentException("Invalid routeTo urn: " + component.routeTo());
        }
        //return tenant exchange name
        return "tenant." + StringUtils.substringBetween(component.urn(), "tenant.", ".");
    }

    public static final String CLASS = "class";
    public static final String COMPONENT = "component";
    public static final String DURATION = "duration";
    public static final String JOB = "job";
    public static final String ROUTE = "route";
    public static final String SIZE = "size";
    public static final String START = "start";
    public static final String SOURCE = "source";
    public static final String TARGET = "target";
    
    public static final Message preProcess(Exchange exchange, ComponentConfig component) {
        
        Message in = exchange.getIn();
        Message out = exchange.getMessage();
        
        String contentType = in.getHeader(Exchange.CONTENT_TYPE, String.class);
        
        out.removeHeaders("*", CLASS, COMPONENT, DURATION, JOB, ROUTE, SIZE, START, SOURCE, TARGET);
        
        if (StringUtils.isNotBlank(contentType)) {
            out.setHeader(SpringRabbitMQConstants.CONTENT_TYPE, contentType);
        }
        
        out.setHeader(CLASS, component.clazz());
        out.setHeader(START, System.currentTimeMillis());
        
        String from = PipelineUtils.convertToShortId(in.getHeader(COMPONENT, String.class));
        String current = PipelineUtils.convertToShortId(component.urn());
        String routeTo = PipelineUtils.convertToShortId(component.routeTo());
        out.setHeader(COMPONENT, current);
        out.setHeader(ROUTE, String.format("%s->%s->%s", from, current, routeTo));
        
        String source = in.getHeader(SOURCE, String.class);
        if (StringUtils.isNotBlank(from)) out.setHeader(SOURCE, source);
        
        String body = exchange.getIn().getBody(String.class);
        out.setBody(body);
        
        return out;
    }
    
    public static final Message postProcess(Exchange exchange, String body) {
        
        Message in = exchange.getIn();
        Message out = exchange.getMessage();
        
        String contentType = in.getHeader(Exchange.CONTENT_TYPE, String.class);
        
        out.removeHeaders("*", CLASS, COMPONENT, DURATION, JOB, ROUTE, SIZE, START, SOURCE, TARGET);
        
        if (StringUtils.isNotBlank(contentType)) {
            out.setHeader(SpringRabbitMQConstants.CONTENT_TYPE, contentType);
        }
        
        if (body != null) {
            out.setBody(body);
            out.setHeader(SIZE, body.length());
        }
        
        Long start = in.getHeader(START, Long.class);
        if (start != null) out.setHeader(DURATION, System.currentTimeMillis() - start);
        
        return out;
    }
    
    final static String convertToShortId(String urn) {
        if (StringUtils.isBlank(urn)) return "";
        String shortId = StringUtils.remove(urn, "tenant.");
        return StringUtils.remove(shortId, "component.");
    }
}