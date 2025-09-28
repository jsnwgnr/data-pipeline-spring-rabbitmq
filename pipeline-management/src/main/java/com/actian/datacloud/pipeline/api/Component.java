package com.actian.datacloud.pipeline.api;

import java.util.LinkedHashMap;
import lombok.Data;

@Data
public class Component {

    String id;
    String name;
    LinkedHashMap<String, String> properties = new LinkedHashMap();
}