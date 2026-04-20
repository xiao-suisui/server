package com.example.server.apply.service;

import com.example.server.apply.config.ThirdPartyUploadProperties;
import com.example.server.exception.BusinessException;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class ApplyImageUploadService {

    private final ThirdPartyUploadProperties properties;
    private final RestTemplate restTemplate = new RestTemplate();

    public ApplyImageUploadService(ThirdPartyUploadProperties properties) {
        this.properties = properties;
    }

    public Map<String, Object> upload(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("图片文件不能为空");
        }
        if (!StringUtils.hasText(properties.getUrl())) {
            throw new BusinessException("未配置第三方图片上传接口: third-party.apply-image.url");
        }

        try {
            ByteArrayResource resource = new ByteArrayResource(file.getBytes()) {
                @Override
                public String getFilename() {
                    return file.getOriginalFilename();
                }
            };

            MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
            body.add("file", resource);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.MULTIPART_FORM_DATA);
            if (StringUtils.hasText(properties.getApiKey())) {
                headers.add(properties.getApiKeyHeader(), properties.getApiKey());
            }

            HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);
            ResponseEntity<String> response = restTemplate.postForEntity(properties.getUrl(), requestEntity, String.class);

            Map<String, Object> result = new LinkedHashMap<>();
            result.put("httpStatus", response.getStatusCode().value());
            result.put("responseBody", response.getBody());
            result.put("message", "图片已转发到第三方上传接口");
            return result;
        } catch (IOException e) {
            throw new BusinessException("读取上传文件失败");
        } catch (Exception e) {
            throw new BusinessException("调用第三方上传失败: " + e.getMessage());
        }
    }
}

