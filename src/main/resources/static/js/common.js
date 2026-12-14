/* =========================================================
   공통 스크립트
   [데모 전용] 관리자 로그인 상태 흉내내기
   - 아직 서버(세션)가 없으니, 화면 오른쪽 아래 버튼으로
     "관리자 화면 / 방문자 화면"을 바꿔가며 확인할 수 있게 함
   - Spring + Thymeleaf 로 옮길 때는 이 파일의 데모 부분을 지우고
     관리자 전용 태그에 th:if="${session.loginManager != null}" 를 붙이면 됨
   ========================================================= */
(function () {
  const KEY = "mj-demo-admin";

  function getAdmin() {
    try { return localStorage.getItem(KEY) === "Y"; } catch (e) { return false; }
  }
  function setAdmin(v) {
    try { localStorage.setItem(KEY, v ? "Y" : "N"); } catch (e) { /* 저장 불가 환경은 무시 */ }
  }

  function apply(isAdmin) {
    document.body.classList.toggle("is-admin", isAdmin);
    const btn = document.querySelector(".demo-toggle");
    if (btn) btn.textContent = isAdmin ? "👤 방문자 화면으로 보기" : "🔒 관리자 화면으로 보기";
  }

  document.addEventListener("DOMContentLoaded", function () {
    // 등록/수정 같은 관리자 전용 화면은 토글 없이 항상 관리자 상태
    if (document.body.classList.contains("is-admin-page")) {
      document.body.classList.add("is-admin");
    } else {
      createToggle();
    }

    // 로그아웃 링크 (데모: 관리자 모드만 끔)
    document.querySelectorAll("[data-demo-logout]").forEach(function (a) {
      a.addEventListener("click", function (e) {
        e.preventDefault();
        setAdmin(false);
        location.href = "list.html"; // 실제: GET /property/logout → 세션 삭제 후 /property/list
      });
    });
  });

  function createToggle() {
    // 데모 토글 버튼 생성
    const btn = document.createElement("button");
    btn.type = "button";
    btn.className = "demo-toggle";
    btn.addEventListener("click", function () {
      const next = !document.body.classList.contains("is-admin");
      setAdmin(next);
      apply(next);
      document.dispatchEvent(new CustomEvent("adminchange")); // 문의 목록 등 다시 그리기용
    });
    document.body.appendChild(btn);
    apply(getAdmin());
  }

  // 다른 스크립트(문의 화면)에서 관리자 여부를 확인할 때 사용
  window.isAdmin = function () { return document.body.classList.contains("is-admin"); };
})();
