package umonaz.omnibus.api.assets.controller;

import java.util.Collections;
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
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.api.assets.request.AssetsRequest;
import umonaz.omnibus.api.assets.response.AssetsResponse;
import umonaz.omnibus.api.assets.swagger.AssetsControllerSwagger;
import umonaz.omnibus.assets.AssetsService;
import umonaz.omnibus.file.MultipartImageFile;

@RestController
@RequiredArgsConstructor
@RequestMapping(value = "/assets")
public class AssetsController implements AssetsControllerSwagger{

    private final AssetsService assetService;

    @Override
    @RequestMapping(method = RequestMethod.GET)
    public ResponseEntity<List<AssetsResponse>> findImages(){
        return ResponseEntity.ok().body(
            //   assetService.findAssets()
            //                 .stream()
            //                 .map(AssetsResponse::of)
            //                 .collect(Collectors.toList())
            Collections.emptyList()
        );
    }

    @Override
    @RequestMapping(value = "/{path}", method = RequestMethod.GET, produces = {MediaType.IMAGE_JPEG_VALUE, MediaType.IMAGE_PNG_VALUE, MediaType.IMAGE_GIF_VALUE})
    public ResponseEntity<byte[]> requestLoadImage(@PathVariable(value = "path") final String path){
        return ResponseEntity.ok( null );
    }

    @Override
    @RequestMapping(value = "/upload", method = RequestMethod.POST, consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<AssetsResponse> requestUploadFile(@RequestPart("file") MultipartFile file){
        return ResponseEntity.ok().body(
            AssetsResponse.of( null)
        );
    }

}
