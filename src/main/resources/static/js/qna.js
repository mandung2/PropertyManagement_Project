/* =========================================================
   문의하기 화면 JS
   - 목록은 Thymeleaf 가 서버에서 그림 (비밀글 내용은 권한이 없으면 HTML 에 없음)
   - 이 파일은 "보내기"만 담당 : 등록 / 본인 확인 / 답변·대댓글 / 문의 수정·삭제 / 댓글 수정·삭제
   - 서버 응답은 { success: true/false, message: "..." }
   - 성공하면 location.reload() 로 새로고침해서 목록을 다시 그림
   ========================================================= */

// ---------------------------------------------------------
// 공통 : JSON 으로 POST 보내고 결과 받기
// ---------------------------------------------------------
async function postJson(url, data) {
  const response = await fetch(url, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(data || {})
  });
  return await response.json();   // { success, message }
}

// ---------------------------------------------------------
// 1) 문의 등록   POST /property/qna/write
// ---------------------------------------------------------
const qnaForm = document.getElementById("qnaForm");

qnaForm.addEventListener("submit", async function (e) {
  e.preventDefault();                 // 폼 기본 전송(새로고침) 막기
  if (!qnaForm.checkValidity()) {     // required / pattern 검사
    qnaForm.reportValidity();
    return;
  }

  const data = {
    qnaUser: qnaForm.qnaUser.value.trim(),
    qnaPhone: qnaForm.qnaPhone.value.trim(),
    qnaTitle: qnaForm.qnaTitle.value.trim(),
    qnaContent: qnaForm.qnaContent.value.trim(),
    qnaSecret: qnaForm.qnaSecret.checked ? "Y" : "N",
    qnaAgree: qnaForm.qnaAgree.checked ? "Y" : "N",
    propertyId: Number(qnaForm.propertyId.value) || 0   // 0 = 일반 문의
  };

  try {
    const result = await postJson("/property/qna/write", data);
    if (result.success) {
      alert("문의가 등록되었습니다.");
      location.href = "/property/qna";   // 1페이지(최신글)로
    } else {
      alert(result.message || "문의 등록에 실패했습니다.");
    }
  } catch (error) {
    alert("오류가 발생했습니다!!");
    console.log(error);
  }
});

// 매물 태그 ✕ → 일반 문의로 바꾸기
const tagRemove = document.getElementById("propertyTagRemove");
if (tagRemove) {
  tagRemove.addEventListener("click", function () {
    document.getElementById("propertyTag").hidden = true;
    document.getElementById("propertyId").value = 0;
  });
}

// ---------------------------------------------------------
// 2) 목록 안의 버튼들 (이벤트 위임 : 목록 전체에 리스너 1개)
// ---------------------------------------------------------
const qnaList = document.getElementById("qnaList");

qnaList.addEventListener("click", async function (e) {
  const btn = e.target.closest("[data-action]");
  if (!btn) return;

  const item = btn.closest(".qna-item");      // 버튼이 속한 문의 1건
  const qnaId = item.dataset.id;              // th:attr="data-id=${qna.qnaId}"
  const action = btn.dataset.action;

  try {
    switch (action) {

      // 본인 확인 창 열기
      case "verify-open": {
        const box = item.querySelector('[data-box="verify"]');
        box.hidden = false;
        box.querySelector('[data-field="verifyPhone"]').focus();
        break;
      }

      // 수정 창 열기 (본인 확인을 마친 작성자)
      case "edit-open":
        item.querySelector('[data-box="edit"]').hidden = false;
        break;

      // 열린 창 닫기
      case "close":
        btn.closest("[data-box]").hidden = true;
        break;

      // 본인 확인   POST /property/qna/{id}/check   { qnaPhone }
      // 성공하면 서버가 세션에 이 글 번호를 저장 → 새로고침하면 내용·수정·삭제·답글이 보임
      case "verify": {
        const phone = item.querySelector('[data-field="verifyPhone"]').value.trim();
        if (!phone) { alert("연락처를 입력해 주세요."); return; }
        const result = await postJson("/property/qna/" + qnaId + "/check", { qnaPhone: phone });
        if (result.success) {
          location.reload();
        } else {
          alert(result.message || "연락처가 일치하지 않습니다.");
        }
        break;
      }

      // 답변(관리자) · 대댓글(작성자)   POST /property/qna/{id}/comment   { commentContent }
      // 관리자인지 작성자인지는 서버가 세션을 보고 정함
      case "comment": {
        const content = item.querySelector('[data-field="commentContent"]').value.trim();
        if (!content) { alert("내용을 입력해 주세요."); return; }
        const result = await postJson("/property/qna/" + qnaId + "/comment", { commentContent: content });
        if (result.success) location.reload();
        else alert(result.message || "등록에 실패했습니다.");
        break;
      }

      // 수정 저장   POST /property/qna/{id}/update   { qnaTitle, qnaContent }
      case "edit-save": {
        const title = item.querySelector('[data-field="editTitle"]').value.trim();
        const content = item.querySelector('[data-field="editContent"]').value.trim();
        if (!title || !content) { alert("제목과 내용을 입력해 주세요."); return; }
        const result = await postJson("/property/qna/" + qnaId + "/update", { qnaTitle: title, qnaContent: content });
        if (result.success) location.reload();
        else alert(result.message || "수정에 실패했습니다.");
        break;
      }

      // 문의 삭제   POST /property/qna/{id}/delete
      // 실제로 지우지 않고 "삭제된 글입니다"로 표시 (관리자 답변은 남음)
      case "delete": {
        if (!confirm("문의를 삭제할까요?")) return;
        const result = await postJson("/property/qna/" + qnaId + "/delete");
        if (result.success) location.reload();
        else alert(result.message || "삭제에 실패했습니다.");
        break;
      }

      // ----- 여기부터 댓글 (버튼이 속한 댓글의 번호 = data-comment-id) -----

      // 댓글 수정 창 열기
      case "comment-edit-open": {
        const comment = btn.closest(".comment");
        comment.querySelector('[data-box="comment-edit"]').hidden = false;
        break;
      }

      // 댓글 수정 저장   POST /property/qna/comment/{commentId}/update   { commentContent }
      case "comment-edit-save": {
        const comment = btn.closest(".comment");
        const commentId = comment.dataset.commentId;
        const content = comment.querySelector('[data-field="commentEditContent"]').value.trim();
        if (!content) { alert("내용을 입력해 주세요."); return; }
        const result = await postJson("/property/qna/comment/" + commentId + "/update", { commentContent: content });
        if (result.success) location.reload();
        else alert(result.message || "수정에 실패했습니다.");
        break;
      }

      // 댓글 삭제   POST /property/qna/comment/{commentId}/delete
      // 실제로 지우지 않고 "삭제된 댓글입니다"로 표시
      case "comment-delete": {
        if (!confirm("댓글을 삭제할까요?")) return;
        const commentId = btn.closest(".comment").dataset.commentId;
        const result = await postJson("/property/qna/comment/" + commentId + "/delete");
        if (result.success) location.reload();
        else alert(result.message || "삭제에 실패했습니다.");
        break;
      }
    }
  } catch (error) {
    alert("오류가 발생했습니다!!");
    console.log(error);
  }
});

// 본인 확인 입력창에서 Enter 로도 확인
qnaList.addEventListener("keydown", function (e) {
  if (e.key === "Enter" && e.target.matches('[data-field="verifyPhone"]')) {
    e.preventDefault();
    e.target.closest(".qna-item").querySelector('[data-action="verify"]').click();
  }
});
