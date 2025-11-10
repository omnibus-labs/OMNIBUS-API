package com.omnibus.infrastructure.filter;

import java.io.IOException;
import java.net.URLDecoder;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import org.apache.commons.lang3.time.StopWatch;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.omnibus.core.lang.MapBuilder;
import com.omnibus.infrastructure.filter.wrapper.CachingRequestWrapper;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@RequiredArgsConstructor
@Slf4j
public class LoggingFilter extends OncePerRequestFilter{

    private final ObjectMapper objectMapper;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        
        StopWatch stopWatch = new StopWatch();
        stopWatch.start();

        // Request 래핑
        CachingRequestWrapper requestWrapper = new CachingRequestWrapper(request);

        // Request 정보 가져오기
        Map<String, String> info = MapBuilder.<String,String>hash()
                                             .p("ip", requestWrapper.getRemoteAddr())
                                             .p("url", URLDecoder.decode(requestWrapper.getRequestURI(),"UTF-8"))
                                             .p("method", requestWrapper.getMethod())
                                             .p("parameter", new String(requestWrapper.getInputStream().readAllBytes(), "UTF-8"))
                                             .build();

        filterChain.doFilter(requestWrapper, response);
        stopWatch.stop();
        info.put("took ms", Long.toString(stopWatch.getTime(TimeUnit.MILLISECONDS)));

        if(log.isInfoEnabled()){
            log.info("\n{}", logFormat(info));
        }

    }
    
    private <K, V> String logFormat(Map<K, V> map){
        String format = new String();
        for(Map.Entry<K, V> entry: map.entrySet()){
            format = format.concat("[ ").concat(entry.getKey().toString()).concat(" ]: ").concat(entry.getValue().toString()).concat("\n");
        }
        return format;
    }

}
