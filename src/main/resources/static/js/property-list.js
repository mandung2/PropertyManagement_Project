/* 매물 보기 화면
   1) 칩(라디오)을 누르면 바로 검색 폼 전송 → 검색어 + 필터가 함께 넘어감
   2) [정적 화면용] 주소창의 값(keyword, type, category)을 읽어 화면에 다시 채움
      → Thymeleaf 로 옮기면 th:value / th:checked 로 대체되므로 2번은 삭제 */
document.addEventListener("DOMContentLoaded", function () {
  const form = document.getElementById("searchForm");

  // 2) 값 유지 (정적 화면 데모용)
  const params = new URLSearchParams(location.search);
  const keyword = params.get("keyword");
  if (keyword) form.keyword.value = keyword;

  ["type", "category"].forEach(function (name) {
    const v = params.get(name);
    if (v === null) return;
    const radio = form.querySelector('input[name="' + name + '"][value="' + v + '"]');
    if (radio) radio.checked = true;
  });

  // 1) 필터 변경 시 자동 검색
  form.querySelectorAll('input[type="radio"]').forEach(function (radio) {
    radio.addEventListener("change", function () { form.submit(); });
  });
});
