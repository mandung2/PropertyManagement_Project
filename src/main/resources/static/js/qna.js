/* =========================================================
   문의하기 화면 (전부 AJAX — 새로고침 없음)

   구성
   1) api        : 서버와 통신하는 함수 모음
                   ※ 지금은 서버가 없어서 아래 fakeDB 로 흉내만 냄
                   ※ Spring 연결 시 각 함수 안의 "실제 코드" 주석으로 바꾸면 됨
   2) state      : 현재 페이지, 본인 확인된 글 번호 등 화면 상태
   3) render     : state + 데이터로 목록 HTML 그리기
   4) 이벤트      : 등록 폼 전송, 목록 안의 버튼들(이벤트 위임)

   권한 정리 (설계서 5. 접근 제어 규칙)
   - 누구나       : 작성, 목록 조회(비밀글은 "비밀글입니다"), 일반글 내용 확인
   - 작성자       : 연락처 확인 후 → 비밀글 보기, 대댓글, 수정, 삭제
   - 관리자       : 모든 글 보기, 답변 작성, 삭제 (수정은 불가)
   ========================================================= */

(function () {
  const PAGE_SIZE = 5;

  /* ---------------------------------------------------------
     [데모용 가짜 DB] — QNA + QNA_COMMENT 테이블 구조를 흉내냄
     실제로는 서버가 연락처(qnaPhone)를 화면으로 절대 보내면 안 됨!
     ---------------------------------------------------------*/
  const propertyTitles = { 12: "보증금 1,000/월 65 역세권 신축 투룸", 11: "한강뷰 오피스텔 전세 3억 2,000", 10: "초품아 30평대 아파트 매매 8억 5,000" };
  let seq = 8;
  const fakeDB = [
    q(7, "김민수", "010-1234-5678", "주차 가능한가요?", "역세권 투룸 매물 주차 몇 대까지 가능한지 궁금합니다.", "N", "2026-12-07 10:20", 12,
      [c(1, "MANAGER", "안녕하세요, MJ부동산입니다.\n세대당 1대 무료 주차 가능합니다.", "2026-12-07 11:02"),
       c(2, "USER", "답변 감사합니다! 이번 주 토요일 방문 가능할까요?", "2026-12-07 11:30")]),
    q(6, "이서연", "010-2222-3333", "전세대출 가능 여부", "전세자금대출 가능한 매물인지 확인 부탁드려요.", "Y", "2026-12-06 16:45", 11, []),
    q(5, "박지훈", "010-5555-1111", "사무실 임대 문의", "5~6명 쓸 사무실 찾고 있습니다. 공덕역 근처 매물 더 있을까요?", "N", "2026-12-06 09:12", null, []),
    q(4, "최유진", "010-9999-0000", "입주 날짜 조율", "1월 말 입주 희망하는데 조율 가능할까요?", "Y", "2026-12-05 14:03", 10,
      [c(3, "MANAGER", "집주인분과 확인해보니 1월 25일 이후 입주 가능합니다.", "2026-12-05 17:40")]),
    q(3, "정하늘", "010-7777-8888", "반려동물 가능한 집 있나요?", "소형견 한 마리 키우는데 가능한 월세 매물 찾습니다.", "N", "2026-12-04 20:31", null,
      [c(4, "MANAGER", "현재 반려동물 가능 매물 2건 있습니다. 매물 보기에서 '원룸'으로 확인해보세요!", "2026-12-05 09:10")]),
    q(2, "한도윤", "010-3333-4444", "토지 매매 상담", "주말농장 용도로 작은 토지 찾고 있어요.", "N", "2026-12-03 13:15", null, []),
  ];
  let commentSeq = 5;

  function q(qnaId, qnaUser, qnaPhone, qnaTitle, qnaContent, qnaSecret, qnaDate, propertyId, comments) {
    return { qnaId, qnaUser, qnaPhone, qnaTitle, qnaContent, qnaSecret, qnaDate, propertyId, comments };
  }
  function c(commentId, commentUsertype, commentContent, commentDate) {
    return { commentId, commentUsertype, commentContent, commentDate };
  }
  function wait() { return new Promise(function (r) { setTimeout(r, 150); }); } // 통신 지연 흉내
  function onlyDigits(s) { return String(s || "").replace(/\D/g, ""); }
  function now() {
    const d = new Date(), p = function (n) { return String(n).padStart(2, "0"); };
    return d.getFullYear() + "-" + p(d.getMonth() + 1) + "-" + p(d.getDate()) + " " + p(d.getHours()) + ":" + p(d.getMinutes());
  }

  /* ---------------------------------------------------------
     1) api — 서버 통신 함수
     ---------------------------------------------------------*/
  const api = {
    // 목록: GET /property/qna/list?page=1
    // 실제 코드: return fetch("/property/qna/list?page=" + page).then(res => res.json());
    async getList(page) {
      await wait();
      const sorted = fakeDB.slice().sort(function (a, b) { return b.qnaDate.localeCompare(a.qnaDate); });
      const list = sorted.slice((page - 1) * PAGE_SIZE, page * PAGE_SIZE).map(function (item) {
        // 서버가 해야 할 일: 볼 권한이 없는 비밀글은 제목·내용·댓글을 빼고 보냄
        const canSee = item.qnaSecret === "N" || window.isAdmin() || state.verified.has(item.qnaId);
        return {
          qnaId: item.qnaId,
          qnaUser: item.qnaUser,
          qnaSecret: item.qnaSecret,
          qnaDate: item.qnaDate,
          propertyTitle: item.propertyId ? propertyTitles[item.propertyId] : null,
		  qnaAnswer: item.comments.some(function (cm) { return cm.commentUsertype === "MANAGER"; }) ? "Y" : "N",
          canSee: canSee,
          qnaTitle: canSee ? item.qnaTitle : null,
          qnaContent: canSee ? item.qnaContent : null,
          comments: canSee ? item.comments : [],
        };
      });
      return { total: fakeDB.length, list: list };
    },

    // 등록: POST /property/qna
    // 실제 코드: return fetch("/property/qna", { method: "POST", headers: {"Content-Type": "application/json"}, body: JSON.stringify(data) }).then(res => res.json());
    async create(data) {
      await wait();
      fakeDB.push(q(seq++, data.qnaUser, data.qnaPhone, data.qnaTitle, data.qnaContent,
        data.qnaSecret, now(), data.propertyId ? Number(data.propertyId) : null, []));
      return { result: "ok" };
    },

    // 본인 확인: POST /property/qna/{id}/check  body: { qnaPhone }
    // 서버가 DB 의 연락처와 비교 → 맞으면 세션에 "확인된 글 번호" 저장 후 { result: "ok" }
    async verify(qnaId, phone) {
      await wait();
      const item = fakeDB.find(function (x) { return x.qnaId === qnaId; });
      return { result: item && onlyDigits(item.qnaPhone) === onlyDigits(phone) ? "ok" : "fail" };
    },

    // 수정: PUT /property/qna/{id}  (작성자만)
    async update(qnaId, data) {
      await wait();
      const item = fakeDB.find(function (x) { return x.qnaId === qnaId; });
      item.qnaTitle = data.qnaTitle;
      item.qnaContent = data.qnaContent;
      return { result: "ok" };
    },

    // 삭제: DELETE /property/qna/{id}  (작성자 또는 관리자 / 댓글도 함께 삭제)
    async remove(qnaId) {
      await wait();
      const i = fakeDB.findIndex(function (x) { return x.qnaId === qnaId; });
      if (i > -1) fakeDB.splice(i, 1);
      return { result: "ok" };
    },

    // 답변·대댓글: POST /property/qna/{id}/comment  body: { commentContent }
    // COMMENT_USERTYPE 은 화면이 아니라 서버가 세션을 보고 정함 (관리자면 MANAGER, 아니면 USER)
    async addComment(qnaId, content) {
      await wait();
      const item = fakeDB.find(function (x) { return x.qnaId === qnaId; });
      item.comments.push(c(commentSeq++, window.isAdmin() ? "MANAGER" : "USER", content, now()));
      return { result: "ok" };
    },
  };

  /* ---------------------------------------------------------
     2) state — 화면 상태
     ---------------------------------------------------------*/
  const state = {
    page: 1,
    verified: new Set(),   // 연락처 확인을 마친 글 번호들
    verifying: null,       // { qnaId, next: "view" | "edit" | "delete" | "reply" }
    editing: null,         // 수정 중인 글 번호
    replying: new Set(),   // 답글 입력창이 열린 글 번호들
  };

  const listEl = document.getElementById("qnaList");
  const totalEl = document.getElementById("qnaTotal");
  const pagingEl = document.getElementById("qnaPaging");

  /* ---------------------------------------------------------
     3) render — 목록 그리기
     ---------------------------------------------------------*/
  function esc(s) {
    return String(s == null ? "" : s).replace(/[&<>"']/g, function (ch) {
      return { "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" }[ch];
    });
  }
  function maskName(n) {
    if (n.length <= 1) return n;
    if (n.length === 2) return n[0] + "*";
    return n[0] + "*".repeat(n.length - 2) + n[n.length - 1];
  }
  function fmt(d) { return d.replace(/-/g, "."); }

  async function load() {
    const data = await api.getList(state.page);
    // 마지막 글을 지워서 빈 페이지가 되면 앞 페이지로
    if (data.list.length === 0 && state.page > 1) { state.page--; return load(); }
    totalEl.textContent = data.total;
    listEl.innerHTML = data.list.length
      ? data.list.map(itemHtml).join("")
      : '<p class="qna-empty">아직 등록된 문의가 없습니다. 첫 문의를 남겨주세요!</p>';
    renderPaging(data.total);
  }

  function itemHtml(item) {
    const admin = window.isAdmin();
    const verified = state.verified.has(item.qnaId);
    const id = item.qnaId;

    // 제목 줄
    let title;
    if (item.canSee) {
      title = (item.propertyTitle ? '<span class="badge badge-dark">' + esc(item.propertyTitle) + "</span>" : "")
        + (item.qnaSecret === "Y" ? "🔒 " : "") + esc(item.qnaTitle);
    } else {
      title = "🔒 비밀글입니다";
    }
    const status = item.qnaAnswer === "Y"? '<span class="status done">답변 완료</span>' : '<span class="status wait">답변 대기</span>';

    // 오른쪽 버튼: 관리자는 삭제만, 그 외는 수정/삭제 (연락처 확인 필요)
    const actions = admin
      ? '<button class="btn btn-danger btn-sm" data-action="delete" data-id="' + id + '">삭제</button>'
      : '<button class="btn btn-outline btn-sm" data-action="edit" data-id="' + id + '">수정</button>'
        + '<button class="btn btn-danger btn-sm" data-action="delete" data-id="' + id + '">삭제</button>';

    let html = '<article class="qna-item">'
      + '<div class="qna-item-head">'
      + '<div><div class="qna-item-title">' + title + status + "</div>"
      + '<p class="qna-meta">' + esc(maskName(item.qnaUser)) + " · " + fmt(item.qnaDate) + "</p></div>"
      + '<div class="qna-item-actions">' + actions + "</div>"
      + "</div>";

    // 본문 또는 수정 폼
    if (state.editing === id && item.canSee) {
      html += '<div class="edit-box">'
        + '<input class="input" type="text" maxlength="100" value="' + esc(item.qnaTitle) + '" data-edit-title>'
        + '<textarea class="textarea" maxlength="600" data-edit-content>' + esc(item.qnaContent) + "</textarea>"
        + '<div class="buttons"><button class="btn btn-outline btn-sm" data-action="edit-cancel">취소</button>'
        + '<button class="btn btn-primary btn-sm" data-action="edit-save" data-id="' + id + '">수정 완료</button></div>'
        + "</div>";
    } else if (item.canSee) {
      html += '<p class="qna-content">' + esc(item.qnaContent) + "</p>";
    } else {
      html += '<p class="qna-secret-msg">작성자와 관리자만 볼 수 있는 글이에요.</p>'
        + '<button class="btn btn-outline btn-sm reply-toggle" data-action="view" data-id="' + id + '">🔒 문의 보기</button>';
    }

    // 본인 확인 박스
    if (state.verifying && state.verifying.qnaId === id) {
      html += '<div class="verify-box">'
        + "<p>본인 확인이 필요해요 <small style=\"font-weight:400;color:var(--text-sub)\">작성 시 입력한 연락처를 적어주세요</small></p>"
        + '<div class="inline"><input class="input" type="tel" placeholder="01012345678" data-verify-phone>'
        + '<button class="btn btn-primary btn-sm" data-action="verify" data-id="' + id + '">확인</button>'
        + '<button class="btn btn-outline btn-sm" data-action="verify-close">닫기</button></div>'
        + '<p class="msg" data-verify-msg hidden>연락처가 일치하지 않습니다.</p>'
        + "</div>";
    }

    // 답변 + 대댓글
    if (item.canSee) {
      if (item.comments.length) {
        html += '<div class="comments">' + item.comments.map(function (cm) {
          const isManager = cm.commentUsertype === "MANAGER";
          return '<div class="comment ' + (isManager ? "manager" : "user") + '">'
            + '<p class="who">↳ ' + (isManager ? "MJ부동산 (관리자)" : esc(maskName(item.qnaUser)) + " (작성자)")
            + "<time>" + fmt(cm.commentDate) + "</time></p>"
            + '<p class="text">' + esc(cm.commentContent) + "</p></div>";
        }).join("") + "</div>";
      }

      if (admin) {
        // 관리자: 답변 입력창 항상 표시
        html += replyBox(id, item.qnaAnswer === "Y" ? "추가 답변을 입력하세요" : "답변을 입력하세요", "답변 등록");
      } else if (item.qnaAnswer=== "Y") {
        // 작성자: 관리자 답변이 있을 때만 대댓글 가능
        if (verified && state.replying.has(id)) {
          html += replyBox(id, "관리자 답변에 대한 댓글을 입력하세요", "등록");
        } else {
          html += '<button class="btn btn-outline btn-sm reply-toggle" data-action="reply-open" data-id="' + id + '">↳ 답글 달기</button>';
        }
      }
    }
    return html + "</article>";
  }

  function replyBox(id, placeholder, btnText) {
    return '<div class="reply-box"><textarea class="textarea" maxlength="600" placeholder="' + placeholder + '" data-reply-text></textarea>'
      + '<button class="btn btn-primary" data-action="reply-save" data-id="' + id + '">' + btnText + "</button></div>";
  }

  function renderPaging(total) {
    const last = Math.max(1, Math.ceil(total / PAGE_SIZE));
    let html = state.page > 1 ? '<a href="#" data-page="' + (state.page - 1) + '">‹</a>' : '<span class="disabled">‹</span>';
    for (let i = 1; i <= last; i++) {
      html += i === state.page ? '<span class="current">' + i + "</span>" : '<a href="#" data-page="' + i + '">' + i + "</a>";
    }
    html += state.page < last ? '<a href="#" data-page="' + (state.page + 1) + '">›</a>' : '<span class="disabled">›</span>';
    pagingEl.innerHTML = html;
  }

  /* ---------------------------------------------------------
     4) 이벤트
     ---------------------------------------------------------*/

  // 4-1) 매물 상세에서 넘어온 경우 매물 태그 표시
  const form = document.getElementById("qnaForm");
  const propertyId = new URLSearchParams(location.search).get("propertyId");
  const tag = document.getElementById("propertyTag");
  if (propertyId && propertyTitles[propertyId]) {
    // 실제: 컨트롤러가 propertyId 로 매물 제목을 조회해 Model 에 담아줌 (또는 AJAX 로 조회)
    tag.hidden = false;
    document.getElementById("propertyTagTitle").textContent = "[" + propertyTitles[propertyId] + "]";
    document.getElementById("propertyId").value = propertyId;
  }
  document.getElementById("propertyTagRemove").addEventListener("click", function () {
    tag.hidden = true;
    document.getElementById("propertyId").value = "";
  });

  // 4-2) 문의 등록
  form.addEventListener("submit", async function (e) {
    e.preventDefault();               // 폼 기본 전송(새로고침) 막기
    if (!form.checkValidity()) {      // required / pattern 검사
      form.reportValidity();
      return;
    }
    const data = {
      qnaUser: form.qnaUser.value.trim(),
      qnaPhone: form.qnaPhone.value.trim(),
      qnaTitle: form.qnaTitle.value.trim(),
      qnaContent: form.qnaContent.value.trim(),
      qnaSecret: form.qnaSecret.checked ? "Y" : "N",
      qnaAgree: form.qnaAgree.checked ? "Y" : "N",
      propertyId: form.propertyId.value || null,
    };
    const btn = form.querySelector('button[type="submit"]');
    btn.disabled = true;
    await api.create(data);
    btn.disabled = false;

    form.reset();
    state.page = 1;                   // 최신글이 보이도록 1페이지로
    await load();
    btn.textContent = "등록 완료 ✓";
    setTimeout(function () { btn.textContent = "문의 남기기"; }, 1500);
  });

  // 4-3) 목록 안의 모든 버튼 — 이벤트 위임 (목록이 다시 그려져도 동작)
  listEl.addEventListener("click", async function (e) {
    const btn = e.target.closest("[data-action]");
    if (!btn) return;
    const action = btn.dataset.action;
    const id = Number(btn.dataset.id);
    const article = btn.closest(".qna-item");

    switch (action) {
      case "view":
        return askVerify(id, "view");

      case "edit":
        if (state.verified.has(id)) { state.editing = id; return load(); }
        return askVerify(id, "edit");

      case "delete":
        if (window.isAdmin() || state.verified.has(id)) return removeQna(id);
        return askVerify(id, "delete");

      case "reply-open":
        if (state.verified.has(id)) { state.replying.add(id); return load(); }
        return askVerify(id, "reply");

      case "verify": {
        const phone = article.querySelector("[data-verify-phone]").value;
        const res = await api.verify(id, phone);
        if (res.result !== "ok") {
          article.querySelector("[data-verify-msg]").hidden = false;
          return;
        }
        const next = state.verifying.next;
        state.verified.add(id);
        state.verifying = null;
        if (next === "edit") state.editing = id;
        if (next === "reply") state.replying.add(id);
        if (next === "delete") return removeQna(id);
        return load();
      }

      case "verify-close":
        state.verifying = null;
        return load();

      case "edit-cancel":
        state.editing = null;
        return load();

      case "edit-save": {
        const t = article.querySelector("[data-edit-title]").value.trim();
        const cnt = article.querySelector("[data-edit-content]").value.trim();
        if (!t || !cnt) { alert("제목과 내용을 입력해주세요."); return; }
        await api.update(id, { qnaTitle: t, qnaContent: cnt });
        state.editing = null;
        return load();
      }

      case "reply-save": {
        const text = article.querySelector("[data-reply-text]").value.trim();
        if (!text) return;
        await api.addComment(id, text);
        state.replying.delete(id);
        return load();
      }
    }
  });

  function askVerify(qnaId, next) {
    state.verifying = { qnaId: qnaId, next: next };
    load().then(function () {
      const input = listEl.querySelector("[data-verify-phone]");
      if (input) input.focus();
    });
  }

  async function removeQna(qnaId) {
    if (!confirm("문의를 삭제할까요? 답변도 함께 삭제됩니다.")) return;
    await api.remove(qnaId);
    state.verified.delete(qnaId);
    await load();
  }

  // 확인 입력창에서 Enter 로도 확인
  listEl.addEventListener("keydown", function (e) {
    if (e.key === "Enter" && e.target.matches("[data-verify-phone]")) {
      e.preventDefault();
      e.target.closest(".verify-box").querySelector('[data-action="verify"]').click();
    }
  });

  // 페이지 이동
  pagingEl.addEventListener("click", function (e) {
    const a = e.target.closest("[data-page]");
    if (!a) return;
    e.preventDefault();
    state.page = Number(a.dataset.page);
    state.verifying = null;
    state.editing = null;
    load();
  });

  // 데모 토글로 관리자/방문자 전환 시 다시 그리기
  document.addEventListener("adminchange", load);

  load();
})();
