package com.actian.datacloud.pipeline.container;

import com.actian.datacloud.oauth.client.DeviceCredentialManager;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class PipelineContainer implements InitializingBean {
    
    @Autowired
    DeviceCredentialManager deviceCredentialManager;

    @Override
    public void afterPropertiesSet() throws Exception {
    }
}