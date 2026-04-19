package com.maintenance.config;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.TimeZone;

/**
 * Jackson JSON配置类
 * 配置日期时间序列化格式
 */
@Configuration
public class JacksonConfig {

    private static final String DATE_TIME_FORMAT = "yyyy-MM-dd HH:mm:ss";
    private static final String DATE_FORMAT = "yyyy-MM-dd";

    /**
     * 配置ObjectMapper，统一日期时间格式
     * @return ObjectMapper实例
     */
    @Bean
    @Primary
    public ObjectMapper objectMapper() {
        ObjectMapper mapper = new ObjectMapper();
        
        // 创建自定义模块
        SimpleModule dateModule = new SimpleModule();
        
        // 配置Date序列化格式
        dateModule.addSerializer(Date.class, new JsonSerializer<Date>() {
            @Override
            public void serialize(Date value, JsonGenerator gen, SerializerProvider serializers) 
                    throws IOException {
                if (value != null) {
                    SimpleDateFormat sdf = new SimpleDateFormat(DATE_TIME_FORMAT);
                    sdf.setTimeZone(TimeZone.getTimeZone("GMT+8"));
                    gen.writeString(sdf.format(value));
                } else {
                    gen.writeNull();
                }
            }
        });
        
        // 配置Date反序列化格式
        dateModule.addDeserializer(Date.class, new JsonDeserializer<Date>() {
            @Override
            public Date deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
                String value = p.getValueAsString();
                if (value == null || value.isEmpty()) {
                    return null;
                }
                try {
                    SimpleDateFormat sdf = new SimpleDateFormat(DATE_TIME_FORMAT);
                    sdf.setTimeZone(TimeZone.getTimeZone("GMT+8"));
                    return sdf.parse(value);
                } catch (ParseException e) {
                    throw new IOException("无法解析日期: " + value, e);
                }
            }
        });
        
        mapper.registerModule(dateModule);
        
        // 禁用将日期写为时间戳格式
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        
        // 设置时区
        mapper.setTimeZone(TimeZone.getTimeZone("GMT+8"));
        
        return mapper;
    }
}
