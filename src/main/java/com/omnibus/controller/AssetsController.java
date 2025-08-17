package com.omnibus.controller;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.omnibus.controller.swagger.AssetsControllerSwagger;
import com.omnibus.dto.assets.AssetsRequest;
import com.omnibus.dto.assets.AssetsResponse;
import com.omnibus.service.AssetsService;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping(value = "/assets")
public class AssetsController implements AssetsControllerSwagger{

    private final AssetsService assetService;

    @Override
    @RequestMapping(method = RequestMethod.GET)
    public ResponseEntity<List<AssetsResponse>> findImages(){
        return ResponseEntity.ok().body(
              assetService.findAssets()
                            .stream()
                            .map(AssetsResponse::of)
                            .collect(Collectors.toList())
        );
    }

    @Override
    @RequestMapping(value = "/{path}", method = RequestMethod.GET, produces = {MediaType.IMAGE_JPEG_VALUE, MediaType.IMAGE_PNG_VALUE, MediaType.IMAGE_GIF_VALUE})
    public ResponseEntity<byte[]> requestLoadImage(@PathVariable(value = "path") final String path){
        return ResponseEntity.ok(assetService.loadAssets(path));
    }

    @Override
    @RequestMapping(value = "/upload", method = RequestMethod.POST, consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<AssetsResponse> requestUploadImage(final HttpServletRequest request , @RequestPart("file") MultipartFile file){
        return ResponseEntity.ok().body(
            AssetsResponse.of(assetService.createAssets(AssetsRequest.of(file,request)))
        );
    }

}
