package com.omnibus.infrastructure.logging;

import java.net.URLDecoder;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import org.apache.commons.lang3.time.StopWatch;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.CodeSignature;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import com.omnibus.core.lang.MapBuilder;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Aspect
@Component
@RequiredArgsConstructor
@Slf4j
public class LoggingAspect {

    @Around("within(com.omnibus.presentation.rest..*Controller)")
    public Object logging(ProceedingJoinPoint pjp) throws Throwable{

        // Request 정보 가져오기
        HttpServletRequest servletRequest = ((ServletRequestAttributes)RequestContextHolder.currentRequestAttributes()).getRequest();

        Map<String, String> info = MapBuilder.<String,String>hash()
                                             .p("url", URLDecoder.decode(servletRequest.getRequestURI(),"UTF-8"))
                                             .p("method", servletRequest.getMethod())
                                             .p("parameter", getParameter(pjp))
                                             .build();

        StopWatch stopWatch = new StopWatch();
        stopWatch.start();
        Object result = pjp.proceed();
        stopWatch.stop();

        info.put("took ms", Long.toString(stopWatch.getTime(TimeUnit.MILLISECONDS)));

        if(log.isInfoEnabled()){
            log.info("\n{}", logFormat(info));
        }

        return result;
    }

    private <K, V> String logFormat(Map<K, V> map){
        String format = new String();
        for(Map.Entry<K, V> entry: map.entrySet()){
            format = format.concat("[ ").concat(entry.getKey().toString()).concat(" ]: ").concat(entry.getValue().toString()).concat("\n");
        }
        return format;
    }

    private String getParameter(ProceedingJoinPoint pjp){
        CodeSignature codeSignature = (CodeSignature) pjp.getSignature();

        Map<String, Object> params = new HashMap<>();

        String[] parameterNames = codeSignature.getParameterNames();
        Object[] args = pjp.getArgs();
        
        Integer parameterNameLength = parameterNames.length;
        for(int a=0; a<parameterNameLength; a++){
            //args는 항상 record이기 때문에 따로 반환 X
            params.put(parameterNames[a], args[a]);
        }

        return params.toString();
    }
}
