package com.cgzd.domain.account.util;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.collect.Lists;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;

import java.io.IOException;
import java.util.List;

import static java.lang.String.format;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
@Slf4j
public class JacksonUtils {

    /**
     * Jackson Object转JsonString.
     */
    public static String jacksonString(Object object) {
        try {
            return new ObjectMapper().writeValueAsString(object);
        } catch (JsonProcessingException e) {
            log.error("--> JsonProcessingException[AnalysisLogAspect - toJsonString]", object);
            return "JsonProcessingException[AnalysisLogAspect - toJsonString]";
        }
    }

    public static String toJSONString(Object object) {
        String str = null;
        ObjectMapper mapper = factoryObjectMapper();
        try {
            str = mapper.writeValueAsString(object);
        } catch (JsonProcessingException e) {
            e.printStackTrace();
        }
        return str;
    }

    public static String toJSONStringFilterNull(Object object) {
        String str = null;
        ObjectMapper mapper = factoryObjectMapper();
        try {
            str = mapper.writeValueAsString(object);
        } catch (JsonProcessingException e) {
            e.printStackTrace();
        }
        return str;
    }

    private static ObjectMapper factoryObjectMapper() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        return mapper;
    }

    public static <T> T toBean(String json, Class<T> clazz) {
        ObjectMapper mapper = factoryObjectMapper();
        T t = null;
        try {
            mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
            t = mapper.readValue(json, clazz);
        } catch (JsonParseException e) {
            e.printStackTrace();
        } catch (JsonMappingException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }

        return t;
    }

    public static <T> List<T> toBeanList(Object objects, Class<T> clazz) {
        List<T> list = null;
        if (objects != null) {
            String jsons = JSONArray.toJSONString(objects);
            list = toBeanList(jsons, clazz);
        }
        return list;
    }

    public static <T> List<T> toBeanList(String jsons, Class<T> clazz) {
        List<T> list = Lists.newArrayList();
        if (StringUtils.isNotBlank(jsons)) {
            JSONArray jsonArray = JSONArray.parseArray(jsons);
            for (Object object : jsonArray) {
                JSONObject json = (JSONObject) object;
                T t = JSON.toJavaObject(json, clazz);
                list.add(t);
            }
        }
        return list;
    }


    public static <T> List<T> json2List(String json, Class<T> clazz) {
        try {
            return JSON.parseArray(json, clazz);
        } catch (Exception e) {
            log.error("解析对象错误:{}", e.getMessage());
        }
        return null;
    }

    public static JSON toJSON(Object object) {
        JSON json = null;
        if (object != null) {
            json = (JSON) JSON.toJSON(object);
        }
        return json;
    }

    public static JSONArray toJSONArray(Object object) {
        JSONArray jsonArray = null;
        if (object != null) {
            jsonArray = (JSONArray) JSON.toJSON(object);
        }
        return jsonArray;
    }

    public static JSONObject toJSONObject(Object object) {
        JSONObject jsonObject = null;
        if (object != null) {
            jsonObject = (JSONObject) JSON.toJSON(object);
        }
        return jsonObject;
    }

    public static JSONObject parseToJSONObject(String str) {
        JSONObject jsonObject = null;
        if (StringUtils.isNotBlank(str)) {
            jsonObject = JSONObject.parseObject(str);
        }
        return jsonObject;
    }

    public static JSONArray parseToJSONArray(String str) {
         final String methodName = "json转json数组对象";
        JSONArray jsonArray = null;
        if (StringUtils.isNotBlank(str)) {
            try {
                jsonArray = JSONArray.parseArray(str);
            } catch (Exception e) {
                String errorMsg = format("[%s] [异常] [str:%s]", methodName,str);
                log.error(errorMsg, e);
            }
        }
        return jsonArray;
    }

    public static <T> T json2Object(String json, TypeReference<T> type) {
        final String methodName = "json2Object";
        try {
            return JSON.parseObject(json, type.getType());
        } catch (Exception e) {
            String errorMsg = format("[%s] [异常] [json:%s] [type:%s]", methodName,json,type.getType());
            log.error(errorMsg, e);
        }
        return null;
    }

    public static <T> T toBean(String json, TypeReference<T> type) {
        final String methodName = "toBean";
        if (StringUtils.isBlank(json)) {
            return null;
        }
        final ObjectMapper objectMapper = factoryObjectMapper();
        try {
            return objectMapper.readValue(json, type);
        } catch (Exception e) {
            String errorMsg = format("[%s] [异常] [json:%s] [type:%s]", methodName,json,type.getType());
            log.error(errorMsg, e);
        }
        return null;
    }
}
