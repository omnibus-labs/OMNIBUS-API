package com.omnibus.infrastructure.filter.wrapper;

import java.io.ByteArrayInputStream;
import java.io.IOException;

import org.apache.commons.io.IOUtils;

import jakarta.servlet.ReadListener;
import jakarta.servlet.ServletInputStream;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;

public class CachingRequestWrapper extends HttpServletRequestWrapper{

    private byte[] body;

    public CachingRequestWrapper(HttpServletRequest request) {
        super(request);
        processCaching(request);
    }

    private void processCaching(HttpServletRequest request){
        try {
            body = IOUtils.toByteArray(request.getInputStream());
        } catch (IOException e) {
            body = new byte[0];
        }
    }
    
    @Override
    public ServletInputStream getInputStream() throws IOException {
        return new CachedServletInputStream(body);
    }

    private final class CachedServletInputStream extends ServletInputStream{

        private final ByteArrayInputStream byteArrayInputStream;

        public CachedServletInputStream(byte[] cachedBody) {
            this.byteArrayInputStream = new ByteArrayInputStream(cachedBody);
        }

        @Override
        public int read() throws IOException {
            return byteArrayInputStream.read();
        }

        @Override
        public boolean isFinished() {
            return byteArrayInputStream.available() == 0;
        }

        @Override
        public boolean isReady() {
            return true;
        }

        @Override
        public void setReadListener(ReadListener listener) {
            // TODO Auto-generated method stub
            throw new UnsupportedOperationException("Unimplemented method 'setReadListener'");
        }
        
    }
}
