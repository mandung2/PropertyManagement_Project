package com.example.property.util;

	import java.io.File;
	import java.io.IOException;
	import java.util.List;
	import java.util.UUID;

	import org.springframework.beans.factory.annotation.Value;
	import org.springframework.stereotype.Component;
	import org.springframework.web.multipart.MultipartFile;

	// 파일을 "폴더에 저장하고, 폴더에서 지우는" 일만 맡는 클래스
	// @Component : Spring이 객체를 만들어 두었다가 필요한 곳(Service)에 @Autowired 로 넣어 준다
	@Component
	public class FileStore {

	    // 허용할 이미지 확장자 목록 (소문자로 비교한다)
	    private static final List<String> IMAGE_EXTENSIONS = List.of("jpg", "jpeg", "png", "gif", "webp");

	    // application.properties 의 file.upload-path (C:/upload/imageboard/)
	    @Value("${file.upload-path}")
	    private String uploadPath;

	    // ────────────────────────────────────────────────
	    // [저장] 업로드된 파일 1개를 폴더에 저장하고, 저장한 이름을 돌려준다
	    //   바다.jpg  →  C:/upload/imageboard/3f2a9c...e1.jpg  →  "3f2a9c...e1.jpg" 반환
	    // ────────────────────────────────────────────────
	    public String storeFile(MultipartFile file) {

	        // 1) 원래 이름에서 확장자만 꺼낸다  "바다.jpg" → ".jpg"
	        String originalName = file.getOriginalFilename();
	        String ext = originalName.substring(originalName.lastIndexOf("."));

	        // 2) 겹치지 않는 새 이름을 만든다  UUID(무작위 고유 번호) + 확장자
	        //    원래 이름 그대로 저장하면 다른 사람이 같은 이름(image.jpg)으로 올릴 때 덮어써진다
	        String savedName = UUID.randomUUID().toString() + ext;

	        // 3) 저장할 폴더가 없으면 만든다 (mkdirs : 중간 폴더까지 한 번에 생성)
	        File folder = new File(uploadPath);
	        if (!folder.exists()) {
	            folder.mkdirs();
	        }

	        // 4) 실제로 디스크에 저장 — transferTo : 업로드된 내용을 지정한 파일로 옮겨 쓴다
	        try {
	            file.transferTo(new File(uploadPath + savedName));
	        } catch (IOException e) {
	            // IOException 은 "체크 예외"라서 그대로 두면 @Transactional 이 DB를 되돌리지 않는다
	            // → RuntimeException 으로 바꿔 던져서, 저장 실패 시 DB 작업도 함께 취소되게 한다
	            throw new RuntimeException("파일 저장에 실패했습니다 : " + originalName, e);
	        }
	        return savedName;
	    }

	    // ────────────────────────────────────────────────
	    // [삭제] 폴더에서 파일 1개를 지운다 (DB 행을 지울 때 함께 호출)
	    // ────────────────────────────────────────────────
	    public void deleteFile(String savedName) {
	        File file = new File(uploadPath + savedName);
	        if (file.exists()) {
	            file.delete();
	        }
	    }

	    // ────────────────────────────────────────────────
	    // [검사] 이미지 확장자인지 확인  "바다.JPG" → jpg → true
	    // ────────────────────────────────────────────────
	    public boolean isImage(MultipartFile file) {
	        String originalName = file.getOriginalFilename();
	        if (originalName == null || !originalName.contains(".")) {
	            return false;   // 확장자가 없는 파일
	        }
	        String ext = originalName.substring(originalName.lastIndexOf(".") + 1).toLowerCase();
	        return IMAGE_EXTENSIONS.contains(ext);
	    }
	}
