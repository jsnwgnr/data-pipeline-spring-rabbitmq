package com.actian.datacloud.pipeline.metadata;

public class PipelineUriBuilder {

    public static final String fromPipelineUri(ComponentConfig component) {
        String exchangeName = PipelineUtils.validateComponentConfig(component);
        String fromParameters = "arg.queue.durable=true";
        return String.format("spring-rabbitmq:%s?queues=%s&routingKey=%s&%s", exchangeName, component.urn(), component.urn(), fromParameters);
    }

    public static final String toPipelineUri(ComponentConfig component) {
        String exchangeName = PipelineUtils.validateComponentConfig(component);
        String toParameters = "arg.queue.durable=true";
        return String.format("spring-rabbitmq:%s?routingKey=%s&%s", exchangeName, component.routeTo(), toParameters);
    }
}