package com.actian.datacloud.pipeline.component;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import com.actian.datacloud.pipeline.metadata.RouterConfig;
import org.apache.commons.lang3.StringUtils;

@Accessors(fluent = true)
@Getter @Setter
@Configuration
public class XmlSplitterConfig implements RouterConfig {

    @Value("${component.urn}")
    String urn;
    @Value("${component.routeTo}")
    String routeTo;
    
    @Value("${splitter.xml.childNode}")
    String childNode;
    @Value("${splitter.xml.inheritNsFromNode:}")
    String inheritNsFromNode;
    
    public String inheritNsFromNode() {
        if (StringUtils.isBlank(inheritNsFromNode)) return null;
        return inheritNsFromNode;
    }
}
