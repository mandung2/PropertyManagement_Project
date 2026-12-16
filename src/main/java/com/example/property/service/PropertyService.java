package com.example.property.service;

import java.util.ArrayList;
import java.util.List;

import org.jspecify.annotations.Nullable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.example.property.dto.PropertyDTO;
import com.example.property.dto.PropertyPhotoDTO;
import com.example.property.mapper.PropertyMapper;
import com.example.property.util.FileStore;

@Service
public class PropertyService {

	// 매물 1개당 사진 최대 10장 
	public static final int MAX_PHOTO_COUNT = 10;

	@Autowired
	private PropertyMapper propertyMapper;

	@Autowired
	private FileStore fileStore;

	// ==================== 매물 ====================

	// 목록 조회
	public List<PropertyDTO> getPropertyList(String keyword,Integer type, Integer category, int offset, int size) {
		return propertyMapper.selectList(keyword, type, category, offset, size);
	}
	
	// 전체 개수
	public int getTotal(String keyword, Integer type, Integer category) {
	    return propertyMapper.selectTotal(keyword, type, category);
	}

	// 상세 조회
	public PropertyDTO getPropertyById(int propertyId) {
		return propertyMapper.selectDetail(propertyId);
	}

	// 매물 등록 : 매물 1행 + 사진 N행
	// @Transactional : 중간에 하나라도 실패하면 앞의 INSERT 까지 전부 취소(ROLLBACK)
	@Transactional
	public void insertProperty(PropertyDTO propertyDTO, List<MultipartFile> files) {

		// 1) 실제로 선택된 파일만 남기고, 개수·확장자 검사 (새 매물이라 기존 사진 0장)
		List<MultipartFile> uploadFiles = removeEmptyFiles(files);
		checkImages(uploadFiles, 0);

		// 2) 매물 INSERT → selectKey 덕분에 propertyDTO.propertyId 에 새 번호가 들어옴
		propertyMapper.insertProperty(propertyDTO);

		// 3) 그 번호로 사진 저장 (순서는 1번부터)
		saveImages(propertyDTO.getPropertyId(), uploadFiles, 1);
	}
	
//	매물 수정 
	@Transactional
	public void updateProperty(PropertyDTO propertyDTO, List<MultipartFile> files, List<Integer> deletePhotoIds) {
	
		int propertyId = propertyDTO.getPropertyId();
		if (deletePhotoIds == null) {
			deletePhotoIds = new ArrayList<>(); //아무것도 체크하지 않으면 null
		}
		
		//글 내용 수정 
		propertyMapper.updateProperty(propertyDTO);
		
		// 선택 이미지 DB행 삭제 
		List<String>deleteFileNames = new ArrayList<>();
		for(int photoId : deletePhotoIds) {
			PropertyPhotoDTO photo = propertyMapper.selectPhoto(photoId);
			//다른 글의 이미지 번호가 넘어오는 거 방지 
			if(photo != null && photo.getPropertyId()==propertyId) {
				propertyMapper.deletePhoto(photoId);
				deleteFileNames.add(photo.getPhotoName());
			}
		}
		
		// 사진 장 수 오버 방지 
		List<MultipartFile> uploadFiles =removeEmptyFiles(files);
		int remainCount = propertyMapper.countByPhotoId(propertyId) - deletePhotoIds.size();
		checkImages(uploadFiles, remainCount);
		
		// 새 이미지 순서 (마지막 순서 +1)
		int startNum = propertyMapper.selectMaxPhotoNum(propertyId)+1;
		saveImages(propertyId, uploadFiles, startNum);
		
		// 실제 파일 지우기 
		for (String savedName : deleteFileNames) {
			fileStore.deleteFile(savedName);
		}
}
	
//	매물 삭제 
	@Transactional
	public void deleteProperty(int propertyId) {
		//지우기 전에 이미지 목록 받아두기 
		List<PropertyPhotoDTO> photoList = propertyMapper.selectPhotoList(propertyId);
		
		//매물 삭제 
		propertyMapper.deletePhotoByProperty(propertyId);	
		propertyMapper.deleteProperty(propertyId);
		
		//폴더안 파일 지우기 
		for (PropertyPhotoDTO photo:photoList) {
			fileStore.deleteFile(photo.getPhotoName());
		}
	}

	// ==================== 사진 ====================

	// 매물의 사진 목록 (상세 화면 슬라이더)
	public List<PropertyPhotoDTO> getPhotoList(int propertyId) {
		return propertyMapper.selectPhotoList(propertyId);
	}

	// 파일을 하나도 고르지 않아도 브라우저는 "빈 파일 1개"를 보낸다 → 빈 파일은 걸러 낸다
	private List<MultipartFile> removeEmptyFiles(List<MultipartFile> files) {
		List<MultipartFile> result = new ArrayList<>();
		if (files == null) {
			return result;
		}
		for (MultipartFile file : files) {
			if (!file.isEmpty()) {
				result.add(file);
			}
		}
		return result;
	}

	// 개수와 확장자 검사 — 문제가 있으면 예외를 던져 Controller 가 화면에 메시지를 보여 주게 한다
	private void checkImages(List<MultipartFile> uploadFiles, int currentCount) {
		if (currentCount + uploadFiles.size() > MAX_PHOTO_COUNT) {
			throw new IllegalArgumentException("사진은 매물 1개에 최대 " + MAX_PHOTO_COUNT + "장까지 올릴 수 있습니다.");
		}
		for (MultipartFile file : uploadFiles) {
			if (!fileStore.isImage(file)) {
				throw new IllegalArgumentException("이미지 파일(jpg, jpeg, png, gif, webp)만 올릴 수 있습니다 : "
						+ file.getOriginalFilename());
			}
		}
	}

	// 파일을 폴더에 저장하고, 사진 1장마다 PROPERTY_PHOTO 1행을 INSERT
	private void saveImages(int propertyId, List<MultipartFile> uploadFiles, int startNum) {
		int photoNum = startNum;
		for (MultipartFile file : uploadFiles) {
			String savedName = fileStore.storeFile(file);   // 폴더에 저장하고 새 파일 이름을 받는다

			PropertyPhotoDTO photo = new PropertyPhotoDTO();
			photo.setPropertyId(propertyId);   // 몇 번 매물의 사진인지
			photo.setPhotoName(savedName);     // PHOTO_NAME : 폴더에 저장된 파일 이름
			photo.setPhotoNum(photoNum);       // PHOTO_NUM  : 사진 순서 (1, 2, 3 …)
			propertyMapper.insertPhoto(photo);

			photoNum++;
		}
	}
	
//	홈
	public  List<PropertyDTO> getLatestList() {
		return propertyMapper.selectLatest();
	}
}
