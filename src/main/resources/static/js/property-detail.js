/* 매물 상세 화면
   1) 사진 슬라이더 (이전/다음 버튼, 키보드 ← → 지원)
   2) 삭제 전 확인창 */
document.addEventListener("DOMContentLoaded", function () {
  // ---------- 1) 슬라이더 ----------
  const slider = document.getElementById("slider");
  if (slider) {
    const track = slider.querySelector(".track");
    const slides = slider.querySelectorAll(".slide");
    const counter = slider.querySelector(".counter");
    const prev = slider.querySelector(".prev");
    const next = slider.querySelector(".next");
    let index = 0;

    function show(i) {
      // 처음/끝에서 넘어가면 반대쪽으로 순환
      index = (i + slides.length) % slides.length;
      track.style.transform = "translateX(" + (-100 * index) + "%)";
      counter.textContent = (index + 1) + " / " + slides.length;
    }

    // 사진이 1장 이하라면 화살표 숨김
    if (slides.length <= 1) {
      prev.hidden = true;
      next.hidden = true;
    }
    prev.addEventListener("click", function () { show(index - 1); });
    next.addEventListener("click", function () { show(index + 1); });
    document.addEventListener("keydown", function (e) {
      if (e.key === "ArrowLeft") show(index - 1);
      if (e.key === "ArrowRight") show(index + 1);
    });
    show(0);
  }

  // ---------- 2) 삭제 확인 ----------
  const deleteForm = document.getElementById("deleteForm");
  if (deleteForm) {
    deleteForm.addEventListener("submit", function (e) {
      if (!confirm("이 매물을 삭제할까요?\n등록된 사진도 함께 삭제됩니다.")) {
        e.preventDefault();
      }
    });
  }
});
