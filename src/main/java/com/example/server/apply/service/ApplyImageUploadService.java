package com.example.server.apply.service;

import com.example.server.apply.config.ThirdPartyUploadProperties;
import com.example.server.exception.BusinessException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Base64;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

@Service
public class ApplyImageUploadService {

    private final ThirdPartyUploadProperties properties;
    private final ObjectMapper objectMapper;
    private final RestTemplate restTemplate = new RestTemplate();
    private static final Pattern SPLIT_PATTERN = Pattern.compile("[\\r\\n,;，；、\\t]+");

    public ApplyImageUploadService(ThirdPartyUploadProperties properties, ObjectMapper objectMapper) {
        this.properties = properties;
        this.objectMapper = objectMapper;
    }

    public Map<String, Object> upload(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("图片文件不能为空");
        }

        try {
            byte[] bytes = file.getBytes();
            String contentType = StringUtils.hasText(file.getContentType()) ? file.getContentType() : "application/octet-stream";
            String fileName = StringUtils.hasText(file.getOriginalFilename()) ? file.getOriginalFilename() : "apply-image";
            String imageBase64 = Base64.getEncoder().encodeToString(bytes);

            Map<String, Object> result = new LinkedHashMap<>();
            result.put("fileName", fileName);
            result.put("contentType", contentType);
            result.put("imageBase64", imageBase64);
            result.put("parsedFields", Collections.emptyMap());

            if (!StringUtils.hasText(properties.getUrl())) {
                result.put("httpStatus", 0);
                result.put("responseBody", null);
                result.put("message", "图片已接收，可直接预览并在确认导入时入库");
                return result;
            }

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

            result.put("httpStatus", response.getStatusCode().value());
            result.put("responseBody", response.getBody());
            result.put("parsedFields", extractApplyFields(response.getBody()));
            result.put("message", "图片已转发到第三方上传接口");
            return result;
        } catch (IOException e) {
            throw new BusinessException("读取上传文件失败");
        } catch (Exception e) {
            throw new BusinessException("调用第三方上传失败: " + e.getMessage());
        }
    }

    private Map<String, Object> extractApplyFields(String responseBody) {
        if (!StringUtils.hasText(responseBody)) {
            return Collections.emptyMap();
        }

        try {
            Object root = objectMapper.readValue(responseBody, Object.class);
            Map<String, Object> flat = new LinkedHashMap<>();
            flatten(root, "", flat);

            Map<String, Object> parsed = new LinkedHashMap<>();
            putIfHasText(parsed, "unitName", firstText(flat,
                    List.of("unitName", "unit_name", "unit", "领用单位", "单位名称")));
            putIfHasText(parsed, "contactPerson", firstText(flat,
                    List.of("contactPerson", "contact_person", "contact", "联系人")));
            putIfHasText(parsed, "contactPhone", firstText(flat,
                    List.of("contactPhone", "contact_phone", "phone", "tel", "联系电话", "联系方式")));
            putIfHasText(parsed, "reason", firstText(flat,
                    List.of("reason", "remark", "领用原因", "申请原因", "事由")));
            putIfHasText(parsed, "preLocation", firstText(flat,
                    List.of("preLocation", "pre_location", "fromLocation", "领用前位置", "原位置")));
            putIfHasText(parsed, "postLocation", firstText(flat,
                    List.of("postLocation", "post_location", "toLocation", "领用后位置", "目标位置")));
            putIfHasText(parsed, "deviceName", firstText(flat,
                    List.of("deviceName", "device_name", "device", "设备名称")));
            putIfHasText(parsed, "assetOwnerSign", firstText(flat,
                    List.of("assetOwnerSign", "asset_owner_sign", "资产负责人签字")));
            putIfHasText(parsed, "applyUnitOwnerSign", firstText(flat,
                    List.of("applyUnitOwnerSign", "apply_unit_owner_sign", "领用单位负责人签字")));
            putIfHasText(parsed, "receiverSign", firstText(flat,
                    List.of("receiverSign", "receiver_sign", "领用人签字")));

            Integer quantity = firstInteger(flat,
                    List.of("quantity", "count", "num", "数量", "申请数量"));
            if (quantity != null) {
                parsed.put("quantity", quantity);
            }

            List<String> configParams = firstStringList(flat,
                    List.of("configParams", "config_params", "params", "设备配置", "配置参数"));
            if (!configParams.isEmpty()) {
                parsed.put("configParams", configParams);
            }

            List<String> serialNumbers = firstStringList(flat,
                    List.of("serialNumbers", "serial_numbers", "snCodes", "sn_code", "sn", "设备SN", "设备序列号"));
            if (!serialNumbers.isEmpty()) {
                parsed.put("serialNumbers", serialNumbers);
            }

            if (!parsed.containsKey("quantity") && parsed.containsKey("serialNumbers")) {
                parsed.put("quantity", ((List<?>) parsed.get("serialNumbers")).size());
            }
            return parsed;
        } catch (Exception e) {
            return Collections.emptyMap();
        }
    }

    private void flatten(Object node, String path, Map<String, Object> out) {
        if (node == null) {
            return;
        }
        if (node instanceof Map<?, ?> map) {
            for (Map.Entry<?, ?> entry : map.entrySet()) {
                String key = String.valueOf(entry.getKey());
                String nextPath = path.isEmpty() ? key : path + "." + key;
                flatten(entry.getValue(), nextPath, out);
            }
            return;
        }
        if (node instanceof Collection<?> collection) {
            int index = 0;
            for (Object value : collection) {
                String nextPath = path + "[" + index + "]";
                flatten(value, nextPath, out);
                index++;
            }
            return;
        }
        out.put(path, node);
    }

    private String firstText(Map<String, Object> flat, List<String> aliases) {
        for (String alias : aliases) {
            Object value = findByAlias(flat, alias);
            if (value != null) {
                String text = String.valueOf(value).trim();
                if (StringUtils.hasText(text)) {
                    return text;
                }
            }
        }
        return null;
    }

    private Integer firstInteger(Map<String, Object> flat, List<String> aliases) {
        String text = firstText(flat, aliases);
        if (!StringUtils.hasText(text)) {
            return null;
        }
        try {
            return Integer.parseInt(text.replaceAll("[^0-9-]", ""));
        } catch (Exception ignore) {
            return null;
        }
    }

    private List<String> firstStringList(Map<String, Object> flat, List<String> aliases) {
        for (String alias : aliases) {
            Object value = findByAlias(flat, alias);
            List<String> parsed = toStringList(value);
            if (!parsed.isEmpty()) {
                return parsed;
            }
        }
        return List.of();
    }

    private Object findByAlias(Map<String, Object> flat, String alias) {
        String normalizedAlias = normalize(alias);
        for (Map.Entry<String, Object> entry : flat.entrySet()) {
            String key = entry.getKey();
            String normalizedKey = normalize(key);
            if (normalizedKey.endsWith(normalizedAlias) || normalizedKey.contains(normalizedAlias)
                    || key.contains(alias)) {
                return entry.getValue();
            }
        }
        return null;
    }

    private List<String> toStringList(Object value) {
        if (value == null) {
            return List.of();
        }
        if (value instanceof Collection<?> collection) {
            Set<String> result = new LinkedHashSet<>();
            for (Object item : collection) {
                if (item == null) {
                    continue;
                }
                String text = String.valueOf(item).trim();
                if (StringUtils.hasText(text)) {
                    result.add(text);
                }
            }
            return result.stream().toList();
        }

        String raw = String.valueOf(value);
        Set<String> result = new LinkedHashSet<>();
        for (String token : SPLIT_PATTERN.split(raw)) {
            String text = token.trim();
            if (StringUtils.hasText(text)) {
                result.add(text);
            }
        }
        return result.stream().toList();
    }

    private String normalize(String text) {
        if (!StringUtils.hasText(text)) {
            return "";
        }
        return text.toLowerCase()
                .replace("_", "")
                .replace("-", "")
                .replace(" ", "")
                .replace(".", "")
                .replace("[", "")
                .replace("]", "");
    }

    private void putIfHasText(Map<String, Object> target, String key, String value) {
        if (StringUtils.hasText(value)) {
            target.put(key, value);
        }
    }
}

