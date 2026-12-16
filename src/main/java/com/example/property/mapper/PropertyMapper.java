package com.example.property.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.example.property.dto.CategoryDTO;
import com.example.property.dto.PropertyDTO;
import com.example.property.dto.PropertyPhotoDTO;
import com.example.property.dto.TradeTypeDTO;

@Mapper
public interface PropertyMapper {
//	홈 (최신매물3개)
	List<PropertyDTO> selectLatest();
	
//	매물 목록(조회)
//	keyword - 검색어, offset - sql조회 시작 위치, size- 한 페이지 표시할 게시글 수 
	List<PropertyDTO> selectList(@Param("keyword")String keyword,
								@Param("type") Integer type,
								@Param("category") Integer category,
								@Param("offset")int offset,
								@Param("size")int size);
	
//	매물 전체 개수 
	int selectTotal (@Param("keyword")String keyword,
					@Param("type")Integer type,
					@Param("category")Integer category);
	
//	매물 상세(조회)
	PropertyDTO selectDetail(@Param("propertyId")int propertyId);
	
	
//	매물 추가 
	void insertProperty(PropertyDTO propertyDTO);
	
//	매물 수정 
	void updateProperty(PropertyDTO propertyDTO);
	
//	매물 삭제 
	void deleteProperty(@Param("propertyId")int propertyId);
	
//	========================사진=================================
	// 사진 1장 저장
	void insertPhoto(PropertyPhotoDTO photoDTO);
	

	// 사진 목록
	List<PropertyPhotoDTO> selectPhotoList(@Param("propertyId") int propertyId);
	
	// 사진 개수 
	int countByPhotoId(@Param("propertyId")int propertyId);
	
	// 사진 조회 (1장)
	PropertyPhotoDTO selectPhoto(@Param("photoId")int photoId);
	
	
	// 사진 삭제 
	void deletePhoto(@Param("photoId")int photoId);
	
	// 매물의 사진 전부 삭제 (매물 삭제 시)
		void deletePhotoByProperty(@Param("propertyId") int propertyId);
	
	// 매물의 가장 큰 사진 순서 (수정 시 새 사진 순서 이어 붙이기, 사진 없으면 0)
		int selectMaxPhotoNum(@Param("propertyId") int propertyId);
		
// ===================== 유형 목록 =====================

	// 거래 유형 전체 (등록·수정 select)
		List<TradeTypeDTO> selectTradeTypeList();

	// 매물 유형 전체 (등록·수정 select)
		List<CategoryDTO> selectCategoryList();
	}
	

