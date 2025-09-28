package com.actian.datacloud.pipeline.api;

import com.actian.datacloud.pipeline.service.PipelineManagementService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PipelineManagementController {

    @Autowired
    PipelineManagementService pipelineManagementService;
}