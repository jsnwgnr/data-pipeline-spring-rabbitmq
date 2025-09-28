package com.actian.datacloud.pipeline.component;

import com.actian.datacloud.pipeline.metadata.PipelineUriBuilder;
import com.actian.datacloud.pipeline.metadata.PipelineUtils;
import java.io.IOException;
import java.io.StringWriter;
import org.apache.camel.AggregationStrategy;
import org.apache.camel.Message;
import org.apache.camel.builder.RouteBuilder;
import org.apache.commons.lang3.StringUtils;
import org.dom4j.Document;
import org.dom4j.DocumentException;
import org.dom4j.DocumentHelper;
import org.dom4j.io.OutputFormat;
import org.dom4j.io.XMLWriter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class XmlAggregator extends RouteBuilder {

    @Autowired
    XmlAggregatorConfig component;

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
                Message newIn = newExchange.getIn();
                String newBody = newIn.getBody(String.class);
                // Not the first message
                if (oldExchange != null) {
                    String oldBody = oldExchange.getIn().getBody(String.class);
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
                Message out = PipelineUtils.postProcess(exchange, body);
            })
            .log("Output: " + simple("${headers}").convertToString())
            .to(toUri);
    }

    protected String appendMessages(String olds, String news) {
        if (StringUtils.isNotBlank(component.childNode()) && StringUtils.isNotBlank(news) && !news.startsWith("<" + component.childNode())) {
            return olds;
        }
        return olds + "\n" + news;
    }

    protected String finalizeMessage(String in) {
        try {
            return prettyPrint("<" + component.parentNode() + ">\n" + in + "\n</" + component.parentNode() + ">", 4, true);
        } catch (Exception ex) {
            log.error("", ex);
            return in;
        }
    }
    
    protected static final String prettyPrint(String xmlString, int indent, boolean skipDeclaration) throws DocumentException, IOException {
        OutputFormat format = OutputFormat.createPrettyPrint();
        format.setIndentSize(indent);
        format.setSuppressDeclaration(skipDeclaration);
        format.setEncoding("UTF-8");
        Document document = DocumentHelper.parseText(xmlString);
        StringWriter sw = new StringWriter();
        XMLWriter writer = new XMLWriter(sw, format);
        writer.write(document);
        return StringUtils.trim(sw.toString());
    }
}
