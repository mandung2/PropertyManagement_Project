/* 매물 등록 / 수정 화면 공통
   1) 새 사진 미리보기 + 개별 삭제 (여러 번 나눠 골라도 누적됨)
   2) [수정 화면] 기존 사진 클릭 → 삭제 예정 표시 (hidden input deletePhotoIds 로 전송)
   3) 상세 설명 글자 수 표시
   4) 전송 전 간단한 검사 */
document.addEventListener("DOMContentLoaded", function () {
  const form = document.getElementById("propertyForm");
  const fileInput = document.getElementById("propertyPhoto");
  const grid = document.getElementById("photoGrid");
  const addBtn = grid.querySelector(".photo-add");

  // ---------- 1) 새 사진 미리보기 ----------
  // input[type=file] 의 files 는 직접 수정이 안 돼서 DataTransfer 에 모아두고 다시 넣어줌
  const picked = new DataTransfer();

  fileInput.addEventListener("change", function () {
    Array.from(fileInput.files).forEach(function (file) {
      if (!file.type.startsWith("image/")) return;
      picked.items.add(file);
    });
    fileInput.files = picked.files;
    renderNewPhotos();
  });

  function renderNewPhotos() {
    grid.querySelectorAll(".photo-item.new").forEach(function (el) { el.remove(); });

    Array.from(picked.files).forEach(function (file, i) {
      const item = document.createElement("div");
      item.className = "photo-item new";

      const img = document.createElement("img");
      img.src = URL.createObjectURL(file);
      img.alt = file.name;
      img.onload = function () { URL.revokeObjectURL(img.src); };
      item.appendChild(img);

      const removeBtn = document.createElement("button");
      removeBtn.type = "button";
      removeBtn.className = "remove";
      removeBtn.textContent = "✕";
      removeBtn.setAttribute("aria-label", file.name + " 빼기");
      removeBtn.addEventListener("click", function () {
        picked.items.remove(i);
        fileInput.files = picked.files;
        renderNewPhotos();
      });
      item.appendChild(removeBtn);

      grid.insertBefore(item, addBtn);
    });
    markMainPhoto();
  }

  // 가장 앞(삭제 예정이 아닌 것)의 사진에 "대표" 표시
  function markMainPhoto() {
    grid.querySelectorAll(".main-badge").forEach(function (b) { b.remove(); });
    const first = grid.querySelector(".photo-item:not(.to-delete)");
    if (first) {
      const badge = document.createElement("span");
      badge.className = "main-badge";
      badge.textContent = "대표";
      first.appendChild(badge);
    }
  }

  // ---------- 2) 수정 화면: 기존 사진 삭제 표시 ----------
  grid.querySelectorAll(".photo-item.existing").forEach(function (item) {
    item.title = "클릭하면 삭제 예정으로 표시됩니다 (다시 클릭하면 취소)";
    item.addEventListener("click", function () {
      const photoId = item.dataset.photoId;
      const isDelete = item.classList.toggle("to-delete");
      const hidden = form.querySelector('input[name="deletePhotoIds"][value="' + photoId + '"]');

      if (isDelete && !hidden) {
        const input = document.createElement("input");
        input.type = "hidden";
        input.name = "deletePhotoIds";   // 컨트롤러: List<Integer> deletePhotoIds
        input.value = photoId;
        form.appendChild(input);
      } else if (!isDelete && hidden) {
        hidden.remove();
      }
      markMainPhoto();
    });
  });
  markMainPhoto();

  // ---------- 3) 글자 수 ----------
  const content = document.getElementById("propertyContent");
  const count = document.getElementById("contentCount");
  function updateCount() { count.textContent = content.value.length.toLocaleString(); }
  content.addEventListener("input", updateCount);
  updateCount();

  // ---------- 4) 전송 전 검사 ----------
  form.addEventListener("submit", function (e) {
    const supply = parseFloat(form.propertySupplyArea.value);
    const exclusive = parseFloat(form.propertyExclusiveArea.value);
    if (!isNaN(supply) && !isNaN(exclusive) && exclusive > supply) {
      e.preventDefault();
      alert("전용면적은 공급면적보다 클 수 없어요.");
      form.propertyExclusiveArea.focus();
    }
  });
});
