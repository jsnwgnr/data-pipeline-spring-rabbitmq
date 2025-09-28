package com.actian.datacloud.pipeline.api;

import java.util.ArrayList;
import lombok.Data;

@Data
public class Pipeline {

    String id;
    String name;
    ArrayList components = new ArrayList();
}