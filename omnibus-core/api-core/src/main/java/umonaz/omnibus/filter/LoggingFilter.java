package umonaz.omnibus.filter;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLDecoder;
import java.util.HashMap;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StopWatch;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
@RequiredArgsConstructor
@Slf4j
public class LoggingFilter extends OncePerRequestFilter {

    private final ObjectMapper objectMapper;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        StopWatch stopWatch = new StopWatch();
        stopWatch.start();
        // Request 정보 가져오기

        Map<String, String> info = new HashMap<String, String>() {
            {
                // 요청 ip 주소
                put("ip", request.getRemoteAddr());

                // 요청한 url
                put("url", URLDecoder.decode(request.getRequestURI(), "UTF-8"));

                put("method", request.getMethod());

                put("parameter", objectMapper.writeValueAsString(request.getParameterMap()));
            }
        };

        filterChain.doFilter(request, response);
        stopWatch.stop();
        info.put("took ms", Long.toString(stopWatch.getTotalTimeMillis()));

        if (log.isInfoEnabled()) {
            log.info("\n{}", logFormat(info));
        }
    }

    private <K, V> String logFormat(Map<K, V> map) {
        String format = new String();
        for (Map.Entry<K, V> entry : map.entrySet()) {
            format = format.concat("[ ")
                    .concat(entry.getKey().toString())
                    .concat(" ]: ")
                    .concat(entry.getValue().toString())
                    .concat("\n");
        }
        return format;
    }
}
