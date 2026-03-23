package com.yezongxi.batch.client;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import java.nio.charset.StandardCharsets;

@Slf4j
@Component
public class BatchProjectClient {
    @Value("${app.external-project.url}")
    private String projectUrl;
    @Value("${app.external-project.api-path}")
    private String apiPath;
    @Value("${app.external-project.retry-count:3}")
    private int retryCount;

    public boolean startBatch(String taskCode, String taskName) throws Exception {
        String url = projectUrl + apiPath;
        log.info("Invoking batch project: url={}, taskCode={}", url, taskCode);
        JSONObject params = new JSONObject();
        params.put("taskCode", taskCode);
        params.put("taskName", taskName);
        
        for (int i = 0; i < retryCount; i++) {
            try {
                return invokeApi(url, params);
            } catch (Exception e) {
                log.warn("Attempt {} failed, retry", i + 1);
                if (i == retryCount - 1) throw e;
                Thread.sleep(1000 * (i + 1));
            }
        }
        return false;
    }

    private boolean invokeApi(String url, JSONObject params) throws Exception {
        CloseableHttpClient httpClient = HttpClients.createDefault();
        HttpPost httpPost = new HttpPost(url);
        httpPost.setHeader("Content-Type", "application/json;charset=utf-8");
        try {
            StringEntity entity = new StringEntity(params.toJSONString(), StandardCharsets.UTF_8);
            httpPost.setEntity(entity);
            CloseableHttpResponse response = httpClient.execute(httpPost);
            try {
                int statusCode = response.getStatusLine().getStatusCode();
                String responseBody = EntityUtils.toString(response.getEntity(), StandardCharsets.UTF_8);
                log.info("Response: statusCode={}, body={}", statusCode, responseBody);
                if (statusCode >= 200 && statusCode < 300) {
                    JSONObject jsonResponse = JSON.parseObject(responseBody);
                    return jsonResponse.getBoolean("success");
                } else {
                    throw new Exception("HTTP error: " + statusCode);
                }
            } finally {
                response.close();
            }
        } finally {
            httpClient.close();
        }
    }
}
