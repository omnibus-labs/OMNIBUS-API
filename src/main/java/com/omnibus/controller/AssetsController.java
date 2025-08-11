package com.omnibus.controller;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import com.omnibus.dto.assets.AssetsRequest;
import com.omnibus.dto.assets.AssetsResponse;
import com.omnibus.service.AssetService;
import com.omnibus.utils.AssetsUtil;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping(value = "/assets")
public class AssetsController {

    private final AssetService assetService;

    @RequestMapping(value = "/upload", method = RequestMethod.POST, consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<AssetsResponse> uploadImage(final HttpServletRequest request , @RequestPart("file") MultipartFile file){
        return ResponseEntity.ok().body(
            AssetsResponse.of(AssetsUtil.getPath(request),
            assetService.createAssets(request, AssetsRequest.of(file)))
        );
    }

    @RequestMapping(value = "/{path}", method = RequestMethod.GET, produces = {MediaType.IMAGE_JPEG_VALUE, MediaType.IMAGE_PNG_VALUE, MediaType.IMAGE_GIF_VALUE})
    public ResponseEntity<byte[]> loadImage(@PathVariable(value = "path") final String path){
        return ResponseEntity.ok(assetService.loadAssets(path));
    }
}
